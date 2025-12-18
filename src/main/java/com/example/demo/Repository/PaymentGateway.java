package com.example.demo.Repository;

import com.example.demo.Dto.PaymentRequestDTO;
import com.example.demo.Dto.PaymentResponseDTO;
import org.springframework.stereotype.Repository;

@Repository
public interface PaymentGateway {

    // Метод для обработки платежа, который принимает запрос и возвращает ответ
    PaymentResponseDTO processPayment(PaymentRequestDTO request);
}
