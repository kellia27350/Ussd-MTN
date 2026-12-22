package com.mtn.ussd.dto;

/**
 * Shows a category with how many products it has.
 * Used by the /categories/summary endpoint.
 */
public class CategorySummary {

    private Long id;
    private String name;
    private String description;
    private int displayOrder;
    private boolean active;
    private long productCount;  // how many products in this category

    public CategorySummary(Long id, String name, String description, 
                          int displayOrder, boolean active, long productCount) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.displayOrder = displayOrder;
        this.active = active;
        this.productCount = productCount;
    }

    // Getters
    public Long getId()             { return id; }
    public String getName()         { return name; }
    public String getDescription()  { return description; }
    public int getDisplayOrder()    { return displayOrder; }
    public boolean isActive()       { return active; }
    public long getProductCount()   { return productCount; }

    // Setters
    public void setId(Long id)                          { this.id = id; }
    public void setName(String name)                    { this.name = name; }
    public void setDescription(String description)      { this.description = description; }
    public void setDisplayOrder(int displayOrder)       { this.displayOrder = displayOrder; }
    public void setActive(boolean active)               { this.active = active; }
    public void setProductCount(long productCount)      { this.productCount = productCount; }
}
