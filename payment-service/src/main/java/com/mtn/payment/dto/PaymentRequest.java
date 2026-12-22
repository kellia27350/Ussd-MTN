package com.mtn.payment.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * ============================================================
 * PAYMENT REQUEST DTO
 * ============================================================
 * This is the shape of the JSON body that ussd-service sends
 * to payment-service when a user confirms a purchase.
 *
 * Example JSON:
 * {
 *   "phoneNumber": "+250780000000",
 *   "productId":   5,
 *   "productName": "1GB Data Bundle",
 *   "amount":      1000.00,
 *   "description": "USSD *140# purchase"
 * }
 *
 * We write getters and setters by hand so there is no dependency
 * on Lombok annotation processing — the class works in any IDE
 * or build environment without extra setup.
 * ============================================================
 */
public class PaymentRequest {

    @NotBlank(message = "Phone number is required")
    private String phoneNumber;    // who is paying

    @NotNull(message = "Product ID is required")
    private Long productId;        // which product was selected

    private String productName;    // name of the product (saved in the transaction record)

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "1.00", message = "Amount must be at least 1 RWF")
    private BigDecimal amount;     // how much to charge

    private String description;    // optional note about the transaction

    // ---- Getters ----

    public String getPhoneNumber()  { return phoneNumber; }
    public Long getProductId()      { return productId; }
    public String getProductName()  { return productName; }
    public BigDecimal getAmount()   { return amount; }
    public String getDescription()  { return description; }

    // ---- Setters ----

    public void setPhoneNumber(String phoneNumber)   { this.phoneNumber = phoneNumber; }
    public void setProductId(Long productId)         { this.productId = productId; }
    public void setProductName(String productName)   { this.productName = productName; }
    public void setAmount(BigDecimal amount)         { this.amount = amount; }
    public void setDescription(String description)   { this.description = description; }
}
