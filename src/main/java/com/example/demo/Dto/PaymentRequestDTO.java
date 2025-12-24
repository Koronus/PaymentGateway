package com.example.demo.Dto;

import jakarta.persistence.Column;

import java.math.BigDecimal;

public class PaymentRequestDTO {
    private String cardNumber;
    private BigDecimal amount; // ИСПРАВЛЕНО: тип String заменен на BigDecimal
    private String currency;
    private String cardholderName;
    private String cvv;            // Новое поле
    private String expiryDate;     // Новое поле в формате "MM/YY


    // ГЕТТЕРЫ (Getters)
    public String getCardNumber() {
        return cardNumber;
    }

    public BigDecimal getAmount() { // ИСПРАВЛЕНО: возвращает BigDecimal
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public String getCardholderName() {
        return cardholderName;
    }

    public String getCvv() {
        return cvv;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    // СЕТТЕРЫ (Setters)
    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public void setAmount(BigDecimal amount) { // ИСПРАВЛЕНО: принимает BigDecimal
        this.amount = amount;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public void setCardholderName(String cardholderName) {
        this.cardholderName = cardholderName;
    }

    public void setCvv(String cvv) {
        this.cvv = cvv;
    }

    public void setExpiryDate(String expiryDate) {
        this.expiryDate = expiryDate;
    }
}
