package com.example.demo.Dto;

public class PaymentResponseDTO {
    private String transactionId;
    private String status;
    private String message;
    private String gateway;

    // Дополнительные поля для детализации ошибки
    private String errorCode;    // Код ошибки (например: INSUFFICIENT_FUNDS)
    private String errorDetails; // Детали ошибки

    // ГЕТТЕРЫ
    public String getTransactionId() {
        return transactionId;
    }
    public String getStatus() {
        return status;
    }
    public String getMessage() {
        return message;
    }
    public String getGateway() {
        return gateway;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getErrorDetails() {
        return errorDetails;
    }

    // СЕТТЕРЫ
    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }
    public void setStatus(String status) {
        this.status = status;
    }
    public void setMessage(String message) {
        this.message = message;
    }
    public void setGateway(String gateway) {
        this.gateway = gateway;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public void setErrorDetails(String errorDetails) {
        this.errorDetails = errorDetails;
    }
}
