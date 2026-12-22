package com.mtn.ussd.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * ============================================================
 * PRODUCT MODEL
 * ============================================================
 * A Product lives inside a Category.
 * When a user picks a category in the USSD menu, they see the
 * list of products inside it.
 *
 * Example products inside "Data Bundles":
 *   500MB for 7 days  — 500 RWF
 *   1GB for 30 days   — 1000 RWF
 * ============================================================
 */
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    // English name shown when the user's language is "en".
    // If null, falls back to the Kinyarwanda name field above.
    @Column
    private String nameEn;

    @Column
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column
    private String validity;

    @Column
    private String dataSize;

    // When set, pressing this product opens another category's product list
    // instead of going to the payment confirmation screen.
    // The target category can be inactive — it just won't appear on the main menu.
    @Column
    private Long subCategoryId;

    // When true, the submenu this product opens is only available on
    // Friday, Saturday and Sunday (Africa/Kigali time).
    // null and false are treated the same — no restriction.
    @Column
    private Boolean weekendOnly;

    // Non-purchase service type. When set, no payment is ever made.
    // Supported values:
    //   COMING_SOON  — not available yet, end session with a message
    //   CALL_ME      — collect a phone number, save a call-me request
    //   MC_ON        — subscribe to Missed Call Alert
    //   MC_OFF       — unsubscribe from Missed Call Alert
    @Column
    private String serviceType;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false)
    private int displayOrder = 0;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // Many products → one category
    // @JsonIgnore stops the full category object from being embedded inside
    // every product response — you already know the categoryId from your request
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    // ---- No-arg constructor ----
    public Product() {}

    // ---- Getters ----
    public Long getId()                 { return id; }
    public String getName()             { return name; }
    public String getNameEn()           { return nameEn; }
    public String getDescription()      { return description; }
    public BigDecimal getPrice()        { return price; }
    public String getValidity()         { return validity; }
    public String getDataSize()         { return dataSize; }
    public boolean isActive()           { return active; }
    public int getDisplayOrder()        { return displayOrder; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public Category getCategory()       { return category; }
    public Long getSubCategoryId()      { return subCategoryId; }
    public Boolean getWeekendOnly()     { return weekendOnly; }
    public String getServiceType()      { return serviceType; }

    // ---- Setters ----
    public void setName(String name)               { this.name = name; }
    public void setNameEn(String nameEn)           { this.nameEn = nameEn; }
    public void setDescription(String description) { this.description = description; }
    public void setPrice(BigDecimal price)         { this.price = price; }
    public void setValidity(String validity)       { this.validity = validity; }
    public void setDataSize(String dataSize)       { this.dataSize = dataSize; }
    public void setActive(boolean active)          { this.active = active; }
    public void setDisplayOrder(int displayOrder)  { this.displayOrder = displayOrder; }
    public void setCategory(Category category)     { this.category = category; }
    public void setSubCategoryId(Long subCategoryId){ this.subCategoryId = subCategoryId; }
    public void setWeekendOnly(Boolean weekendOnly)  { this.weekendOnly = weekendOnly; }
    public void setServiceType(String serviceType)   { this.serviceType = serviceType; }
}
