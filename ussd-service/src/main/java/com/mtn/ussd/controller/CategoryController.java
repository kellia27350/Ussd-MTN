package com.mtn.ussd.controller;

import com.mtn.ussd.dto.CategoryRequest;
import com.mtn.ussd.dto.CategorySummary;
import com.mtn.ussd.model.Category;
import com.mtn.ussd.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST API for categories.
 *
 * PUBLIC (no token needed):
 *   GET /categories       — active categories only
 *   GET /categories/all   — all including inactive
 *   GET /categories/{id}  — one category
 *
 * ADMIN only (requires Bearer token):
 *   POST   /categories
 *   PUT    /categories/{id}
 *   DELETE /categories/{id}
 */
@RestController
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /**
     * GET /categories/summary
     * Shows all categories with product count.
     * 0 means that category is empty — no products yet.
     */
    @GetMapping("/summary")
    public ResponseEntity<List<CategorySummary>> getSummary() {
        return ResponseEntity.ok(categoryService.getCategorySummary());
    }

    @GetMapping
    public ResponseEntity<List<Category>> getActiveCategories() {
        return ResponseEntity.ok(categoryService.getActiveCategories());
    }

    @GetMapping("/all")
    public ResponseEntity<List<Category>> getAllCategories() {
        return ResponseEntity.ok(categoryService.getAllCategories());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Category> getCategoryById(@PathVariable Long id) {
        return ResponseEntity.ok(categoryService.getCategoryById(id));
    }

    @PostMapping
    public ResponseEntity<Category> createCategory(@Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryService.createCategory(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Category> updateCategory(@PathVariable Long id,
                                                   @Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.ok(categoryService.updateCategory(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}
