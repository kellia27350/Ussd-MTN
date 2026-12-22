package com.mtn.ussd.service;

import com.mtn.ussd.dto.CategoryRequest;
import com.mtn.ussd.dto.CategorySummary;
import com.mtn.ussd.model.Category;
import com.mtn.ussd.repository.CategoryRepository;
import com.mtn.ussd.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Business logic for categories.
 * Only ADMINs can create/update/delete. Anyone can read.
 */
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository   productRepository;

    public CategoryService(CategoryRepository categoryRepository,
                           ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository  = productRepository;
    }

    /**
     * Get all categories with their product counts.
     * productCount = 0 means that category is empty — no products yet.
     */
    public List<CategorySummary> getCategorySummary() {
        return categoryRepository.findAll().stream()
            .map(cat -> new CategorySummary(
                cat.getId(),
                cat.getName(),
                cat.getDescription(),
                cat.getDisplayOrder(),
                cat.isActive(),
                productRepository.findByCategoryId(cat.getId()).size()
            ))
            .collect(Collectors.toList());
    }

    public List<Category> getActiveCategories() {
        return categoryRepository.findByActiveTrueOrderByDisplayOrderAsc();
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Category not found with ID: " + id));
    }

    public Category createCategory(CategoryRequest request) {
        if (categoryRepository.existsByName(request.getName())) {
            throw new RuntimeException("A category named '" + request.getName() + "' already exists.");
        }
        Category category = new Category();
        category.setName(request.getName());
        category.setNameEn(request.getNameEn());
        category.setDescription(request.getDescription());
        category.setDisplayOrder(request.getDisplayOrder());
        category.setActive(request.isActive());
        return categoryRepository.save(category);
    }

    public Category updateCategory(Long id, CategoryRequest request) {
        Category existing = getCategoryById(id);
        existing.setName(request.getName());
        existing.setNameEn(request.getNameEn());
        existing.setDescription(request.getDescription());
        existing.setDisplayOrder(request.getDisplayOrder());
        existing.setActive(request.isActive());
        return categoryRepository.save(existing);
    }

    public void deleteCategory(Long id) {
        categoryRepository.delete(getCategoryById(id));
    }
}
