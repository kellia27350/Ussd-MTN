package com.mtn.payment.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PaymentResponse {

    private String status; // "SUCCESS" or "FAILED"
    private String transactionRef; // unique reference number e.g. TXN-20241118-000001
    private String phoneNumber; // the person who paid
    private BigDecimal amount; // amount that was charged
    private String message; // human-readable result message
    private LocalDateTime timestamp; // when the transaction was processed

    // ---- All-args constructor — used by PaymentService to build the response ----
    public PaymentResponse(String status, String transactionRef, String phoneNumber,
            BigDecimal amount, String message, LocalDateTime timestamp) {
        this.status = status;
        this.transactionRef = transactionRef;
        this.phoneNumber = phoneNumber;
        this.amount = amount;
        this.message = message;
        this.timestamp = timestamp;
    }

    // ---- No-arg constructor — needed by Jackson to deserialize JSON ----
    public PaymentResponse() {
    }

    // ---- Getters ----

    public String getStatus() {
        return status;
    }

    public String getTransactionRef() {
        return transactionRef;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    // ---- Setters ----

    public void setStatus(String status) {
        this.status = status;
    }

    public void setTransactionRef(String transactionRef) {
        this.transactionRef = transactionRef;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
