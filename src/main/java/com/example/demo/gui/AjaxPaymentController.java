package com.example.demo.gui;

import com.example.demo.Dto.PaymentRequestDTO;
import com.example.demo.Dto.PaymentResponseDTO;
import com.example.demo.Repository.PaymentGateway;
import com.example.demo.Service.MockPaymentGateway;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Этот контроллер используется специально для AJAX-запросов
 * из формы, чтобы возвращать чистый JSON, а не HTML-шаблон.
 */
@RestController
@RequestMapping("/ajax/mock-payment")
public class AjaxPaymentController {

    private final MockPaymentGateway mockPaymentGateway;

    // В конструкторе меняем PaymentGateway на MockPaymentGateway
    public AjaxPaymentController(MockPaymentGateway mockPaymentGateway) {
        this.mockPaymentGateway = mockPaymentGateway;
    }

    @PostMapping("/process-ajax")
    public PaymentResponseDTO process(@RequestBody PaymentRequestDTO request) {
        return mockPaymentGateway.processPayment(request);
    }

    // НОВЫЙ endpoint для verify-otp (просто вызывает ту же логику)
    @PostMapping("/verify-otp")
    public PaymentResponseDTO verifyOtp(@RequestBody PaymentRequestDTO request) {
        // Можно добавить логирование или валидацию
        System.out.println("AJAX verify-otp called for card: " +
                request.getCardNumber().substring(0, 6) + "******");

        // Вызываем ту же самую логику платежа
        return mockPaymentGateway.processPayment(request);
    }
}
