package com.example.demo.Service;
//
//import com.example.PaymentGatewayEmulator.dto.PaymentRequestDTO;
//import com.example.PaymentGatewayEmulator.dto.PaymentResponseDTO;
import com.example.demo.Dto.PaymentRequestDTO;
import com.example.demo.Dto.PaymentResponseDTO;
import com.example.demo.Model.BankUser;
import com.example.demo.Repository.BankUserRepository;
import com.example.demo.Repository.PaymentGateway;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Optional;
import java.util.UUID;

@Service
public class MockPaymentGateway implements PaymentGateway {

    @Autowired
    private BankUserRepository bankUserRepository;

    public PaymentResponseDTO processPayment(PaymentRequestDTO request) {
        PaymentResponseDTO response = new PaymentResponseDTO();
        response.setTransactionId(UUID.randomUUID().toString());

        // 1. Поиск карты в базе
        Optional<BankUser> userOpt = bankUserRepository.findByCardNumber(request.getCardNumber());

        if (userOpt.isEmpty()) {
            response.setStatus("FAILED");
            response.setMessage("Карта не найдена в базе банка");
            response.setErrorCode("CARD_NOT_FOUND");
            response.setErrorDetails("Карта " + maskCard(request.getCardNumber()) + " не зарегистрирована в системе");
            return response;
        }

        BankUser user = userOpt.get();

        // 2. Проверка CVV/CVC кода карты
        if (!isCVVValid(user.getCodeReverse(), request.getCvv())) {
            response.setStatus("FAILED");
            response.setMessage("Неверный CVV/CVC код");
            response.setErrorCode("INVALID_CVV");
            response.setErrorDetails("Введен неверный код безопасности карты");
            return response;
        }

        // 3. Проверка срока действия карты
        if (isCardExpired(user.getExpirationDate(), request.getExpiryDate())) {
            response.setStatus("FAILED");
            response.setMessage("Срок действия карты истек");
            response.setErrorCode("CARD_EXPIRED");
            response.setErrorDetails("Карта просрочена");
            return response;
        }

        // 4. Проверка владельца карты
        if (!isCardHolderValid(user.getCardholderName(), request.getCardholderName())) {
            response.setStatus("FAILED");
            response.setMessage("Неверное имя владельца карты");
            response.setErrorCode("INVALID_CARDHOLDER");
            response.setErrorDetails("Имя владельца карты не совпадает");
            return response;
        }

        // 5. Проверка блокировки
        if (user.isBlocked()) {
            response.setStatus("FAILED");
            response.setMessage("Карта заблокирована");
            response.setErrorCode("CARD_BLOCKED");
            response.setErrorDetails("Карта заблокирована администратором");
            return response;
        }

        // 6. Проверка баланса
        BigDecimal amountToPay = request.getAmount();
        if (user.getBalance().compareTo(amountToPay) < 0) {
            response.setStatus("FAILED");
            response.setMessage("Недостаточно средств.");
            response.setErrorCode("INSUFFICIENT_FUNDS");
            response.setErrorDetails("Необходимо пополнить карту");
            return response;
        }

        // 7. Списание и сохранение
        user.setBalance(user.getBalance().subtract(amountToPay));
        bankUserRepository.save(user);

        response.setStatus("SUCCESS");
        response.setMessage("Оплачено успешно");
        response.setGateway("MockBankGateway");

        return response;
    }

    /**
     * Проверка CVV/CVC кода
     */
    private boolean isCVVValid(String storedCVV, String providedCVV) {
        if (storedCVV == null || providedCVV == null) {
            return false;
        }

        // Убираем пробелы и сравниваем
        return storedCVV.trim().equals(providedCVV.trim());
    }

    /**
     * Проверка срока действия карты
     * Предполагается, что expirationDate хранится в формате LocalDate или String
     */
    private boolean isCardExpired(Object storedExpiry, String providedExpiry) {
        if (storedExpiry == null || providedExpiry == null) {
            return true; // Если данных нет - считаем карту просроченной
        }

        try {
            // Преобразуем введенную дату из формата "MM/YY"
            YearMonth providedYearMonth = parseExpiryDate(providedExpiry);

            // Преобразуем сохраненную дату
            YearMonth storedYearMonth;

            if (storedExpiry instanceof java.time.LocalDate) {
                LocalDate storedDate = (LocalDate) storedExpiry;
                storedYearMonth = YearMonth.from(storedDate);
            } else if (storedExpiry instanceof String) {
                storedYearMonth = parseExpiryDate((String) storedExpiry);
            } else {
                return true; // Неизвестный формат
            }

            // Сравниваем даты
            return providedYearMonth.isBefore(storedYearMonth);

        } catch (Exception e) {
            // Если ошибка парсинга - считаем карту просроченной
            return true;
        }
    }

    /**
     * Парсинг даты из формата "MM/YY"
     */
    private YearMonth parseExpiryDate(String expiryDate) {
        if (expiryDate == null || !expiryDate.matches("^(0[1-9]|1[0-2])/[0-9]{2}$")) {
            throw new IllegalArgumentException("Неверный формат даты: " + expiryDate);
        }

        String[] parts = expiryDate.split("/");
        int month = Integer.parseInt(parts[0]);
        int year = 2000 + Integer.parseInt(parts[1]); // Преобразуем "25" в 2025

        return YearMonth.of(year, month);
    }

    /**
     * Форматирование даты для отображения
     */
    private String formatExpiryDate(Object expiryDate) {
        if (expiryDate == null) return "N/A";

        try {
            if (expiryDate instanceof LocalDate) {
                LocalDate date = (LocalDate) expiryDate;
                return String.format("%02d/%02d",
                        date.getMonthValue(),
                        date.getYear() % 100); // Берем последние 2 цифры года
            } else if (expiryDate instanceof String) {
                return (String) expiryDate;
            } else {
                return expiryDate.toString();
            }
        } catch (Exception e) {
            return "Invalid date";
        }
    }

    private String maskCard(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 8) return "****";
        String clean = cardNumber.replaceAll("\\s+", "");
        return clean.substring(0, 6) + "******" + clean.substring(clean.length() - 4);
    }

    private boolean isCardHolderValid(String dbName, String requestName) {
        if (dbName == null || requestName == null) {
            return false;
        }

        String normalizedDbName = dbName.trim().toUpperCase();
        String normalizedRequestName = requestName.trim().toUpperCase();

        return normalizedDbName.equals(normalizedRequestName);
    }
}