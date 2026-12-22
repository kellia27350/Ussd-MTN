package com.mtn.payment.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * ============================================================
 * TRANSACTION MODEL
 * ============================================================
 * Every payment attempt is saved as a Transaction row in the database.
 * Whether the payment succeeds or fails, we always record it.
 *
 * We write the getters and setters by hand here instead of using
 * Lombok @Data — this avoids any compiler-plugin configuration issues
 * and makes the code completely transparent (you can see every method).
 *
 * Transaction statuses:
 *   PENDING  → payment is being processed right now
 *   SUCCESS  → payment went through successfully
 *   FAILED   → payment failed (not enough balance, error, etc.)
 *   REVERSED → payment was reversed / refunded
 * ============================================================
 */
@Entity
@Table(name = "transactions")
public class Transaction {

    // ---- Fields ----

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String transactionRef;   // unique ref, e.g. "TXN-20241118-000001"

    @Column(nullable = false)
    private String phoneNumber;      // the buyer, e.g. "+250780000000"

    @Column(nullable = false)
    private Long productId;          // which product was purchased

    @Column(nullable = false)
    private String productName;      // name of the product at purchase time

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;       // amount charged in RWF

    @Column
    private String description;      // optional note, e.g. "USSD *140# purchase"

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionStatus status = TransactionStatus.PENDING;

    @Column
    private String failureReason;    // only filled in when status = FAILED

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();   // set once on creation

    @Column
    private LocalDateTime completedAt;  // set when the transaction finishes (success or fail)

    // ---- No-arg constructor — required by JPA ----
    // JPA needs to be able to create an empty object and then fill the fields itself.
    public Transaction() {}

    // ---- Getters — allow other classes to READ the fields ----

    public Long getId()                       { return id; }
    public String getTransactionRef()         { return transactionRef; }
    public String getPhoneNumber()            { return phoneNumber; }
    public Long getProductId()                { return productId; }
    public String getProductName()            { return productName; }
    public BigDecimal getAmount()             { return amount; }
    public String getDescription()            { return description; }
    public TransactionStatus getStatus()      { return status; }
    public String getFailureReason()          { return failureReason; }
    public LocalDateTime getCreatedAt()       { return createdAt; }
    public LocalDateTime getCompletedAt()     { return completedAt; }

    // ---- Setters — allow other classes to SET the fields ----

    public void setTransactionRef(String transactionRef)   { this.transactionRef = transactionRef; }
    public void setPhoneNumber(String phoneNumber)         { this.phoneNumber = phoneNumber; }
    public void setProductId(Long productId)               { this.productId = productId; }
    public void setProductName(String productName)         { this.productName = productName; }
    public void setAmount(BigDecimal amount)               { this.amount = amount; }
    public void setDescription(String description)         { this.description = description; }
    public void setStatus(TransactionStatus status)        { this.status = status; }
    public void setFailureReason(String failureReason)     { this.failureReason = failureReason; }
    public void setCompletedAt(LocalDateTime completedAt)  { this.completedAt = completedAt; }

    // ---- Enum — the possible states a transaction can be in ----
    public enum TransactionStatus {
        PENDING,   // still being processed
        SUCCESS,   // completed successfully
        FAILED,    // failed for some reason
        REVERSED   // money was returned / refunded
    }
}
