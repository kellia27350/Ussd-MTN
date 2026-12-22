package com.mtn.ussd.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * JSON body for creating or updating a category.
 *
 * Example:
 * { "name": "Data Bundles", "description": "Internet packages", "displayOrder": 1 }
 */
public class CategoryRequest {

    @NotBlank(message = "Category name is required")
    private String name;

    // Optional English name. If provided, shown when user language is "en".
    private String nameEn;

    private String description;

    @Min(value = 0, message = "Display order must be 0 or greater")
    private int displayOrder = 0;

    private boolean active = true;

    // ---- Getters ----
    public String getName()        { return name; }
    public String getNameEn()      { return nameEn; }
    public String getDescription() { return description; }
    public int getDisplayOrder()   { return displayOrder; }
    public boolean isActive()      { return active; }

    // ---- Setters ----
    public void setName(String name)               { this.name = name; }
    public void setNameEn(String nameEn)           { this.nameEn = nameEn; }
    public void setDescription(String description) { this.description = description; }
    public void setDisplayOrder(int displayOrder)  { this.displayOrder = displayOrder; }
    public void setActive(boolean active)          { this.active = active; }
}
