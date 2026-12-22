package com.mtn.ussd.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * JSON body for creating or updating a product.
 *
 * Example:
 * {
 *   "name": "1GB Data Bundle", "price": 1000.00,
 *   "validity": "30 days", "dataSize": "1GB", "categoryId": 1
 * }
 */
public class ProductRequest {

    @NotBlank(message = "Product name is required")
    private String name;

    private String description;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    private BigDecimal price;

    private String validity;
    private String dataSize;

    @NotNull(message = "Category ID is required")
    private Long categoryId;

    private int displayOrder = 0;
    private boolean active = true;

    // ---- Getters ----
    public String getName()        { return name; }
    public String getDescription() { return description; }
    public BigDecimal getPrice()   { return price; }
    public String getValidity()    { return validity; }
    public String getDataSize()    { return dataSize; }
    public Long getCategoryId()    { return categoryId; }
    public int getDisplayOrder()   { return displayOrder; }
    public boolean isActive()      { return active; }

    // ---- Setters ----
    public void setName(String name)               { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setPrice(BigDecimal price)         { this.price = price; }
    public void setValidity(String validity)       { this.validity = validity; }
    public void setDataSize(String dataSize)       { this.dataSize = dataSize; }
    public void setCategoryId(Long categoryId)     { this.categoryId = categoryId; }
    public void setDisplayOrder(int displayOrder)  { this.displayOrder = displayOrder; }
    public void setActive(boolean active)          { this.active = active; }
}
