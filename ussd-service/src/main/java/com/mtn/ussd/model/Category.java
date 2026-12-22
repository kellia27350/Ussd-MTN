package com.mtn.ussd.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDateTime;
import java.util.List;

/**
 * ============================================================
 * CATEGORY MODEL
 * ============================================================
 * A Category is the top-level menu item a user sees when they
 * dial *140#. Examples: Airtime, Data Bundles, Voice Bundles.
 *
 * One category holds many products (one-to-many relationship).
 * ============================================================
 */
@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    // English name shown when the user's language is "en".
    // If null, falls back to the Kinyarwanda name field above.
    @Column
    private String nameEn;

    @Column
    private String description;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false)
    private int displayOrder = 0;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // One category → many products
    // @JsonIgnore means: when we return a Category as JSON, do NOT include
    // the products list inside it. Get products separately via /products?categoryId=1
    @JsonIgnore
    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Product> products;

    // ---- No-arg constructor — required by JPA ----
    public Category() {}

    // ---- Getters ----
    public Long getId()                    { return id; }
    public String getName()                { return name; }
    public String getNameEn()              { return nameEn; }
    public String getDescription()         { return description; }
    public boolean isActive()              { return active; }
    public int getDisplayOrder()           { return displayOrder; }
    public LocalDateTime getCreatedAt()    { return createdAt; }
    public List<Product> getProducts()     { return products; }

    // ---- Setters ----
    public void setName(String name)               { this.name = name; }
    public void setNameEn(String nameEn)           { this.nameEn = nameEn; }
    public void setDescription(String description) { this.description = description; }
    public void setActive(boolean active)          { this.active = active; }
    public void setDisplayOrder(int displayOrder)  { this.displayOrder = displayOrder; }
    public void setProducts(List<Product> products){ this.products = products; }
}
