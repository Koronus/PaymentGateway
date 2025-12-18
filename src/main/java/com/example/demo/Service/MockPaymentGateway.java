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
            return response;
        }

        BankUser user = userOpt.get();

        // 2. ПРОВЕРКА ВЛАДЕЛЬЦА КАРТЫ (НОВАЯ ПРОВЕРКА!)
        if (!isCardHolderValid(user.getCardholderName(), request.getCardholderName())) {
            response.setStatus("FAILED1");
            response.setMessage("Неверное имя владельца карты");
            return response;
        }

        // 3. Проверка блокировки
        if (user.isBlocked()) {
            response.setStatus("FAILED");
            response.setMessage("Карта заблокирована");
            return response;
        }

        // 4. Проверка баланса
        BigDecimal amountToPay = request.getAmount();
        if (user.getBalance().compareTo(amountToPay) < 0) {
            response.setStatus("FAILED");
            response.setMessage("Недостаточно средств. Баланс: " + user.getBalance());
            return response;
        }

        // 5. Списание и сохранение
        user.setBalance(user.getBalance().subtract(amountToPay));
        bankUserRepository.save(user);

        response.setStatus("SUCCESS");
        response.setMessage("Оплачено успешно. Остаток: " + user.getBalance());
        response.setGateway("MockBankGateway");

        return response;
    }

    private boolean isCardHolderValid(String dbName, String requestName) {
        if (dbName == null || requestName == null) {
            return false;
        }

        // Убираем лишние пробелы и приводим к одному регистру для сравнения
        String normalizedDbName = dbName.trim().toUpperCase();
        String normalizedRequestName = requestName.trim().toUpperCase();

        return normalizedDbName.equals(normalizedRequestName);
    }

}