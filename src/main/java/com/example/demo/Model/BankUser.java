package com.example.demo.Model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "bank_users") // Название таблицы в базе данных
public class BankUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "card_number", unique = true, nullable = false)
    private String cardNumber;

    @Column(name = "cardholder_name")
    private String cardholderName;

    @Column(nullable = false)
    private BigDecimal balance;

    @Column(name = "is_blocked")
    private boolean isBlocked;

    @Column(name = "cvv_cvc_code")
    private String codeReverse;

    @Column(name = "expiration_date")
    private LocalDate expirationDate;

    // Конструктор без параметров (обязателен для JPA)
    public BankUser() {
    }

    // Конструктор для удобства (используется в генераторе)

    public BankUser(Long id, String cardNumber, String cardholderName, BigDecimal balance, boolean isBlocked, String codeReverse, LocalDate expirationDate) {
        this.id = id;
        this.cardNumber = cardNumber;
        this.cardholderName = cardholderName;
        this.balance = balance;
        this.isBlocked = isBlocked;
        this.codeReverse = codeReverse;
        this.expirationDate = expirationDate;
    }


    // --- ГЕТТЕРЫ И СЕТТЕРЫ ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public String getCardholderName() {
        return cardholderName;
    }

    public void setCardholderName(String cardholderName) {
        this.cardholderName = cardholderName;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public boolean isBlocked() {
        return isBlocked;
    }

    public void setBlocked(boolean blocked) {
        isBlocked = blocked;
    }

    public String getCodeReverse() {
        return codeReverse;
    }

    public void setCodeReverse(String codeReverse) {
        this.codeReverse = codeReverse;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(LocalDate expirationDate) {
        this.expirationDate = expirationDate;
    }
}
