package com.mtn.ussd.service;

import com.mtn.ussd.dto.ProductRequest;
import com.mtn.ussd.model.Category;
import com.mtn.ussd.model.Product;
import com.mtn.ussd.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Business logic for products.
 * Products live inside categories.
 */
@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryService   categoryService;

    public ProductService(ProductRepository productRepository,
                          CategoryService categoryService) {
        this.productRepository = productRepository;
        this.categoryService   = categoryService;
    }

    public List<Product> getActiveProductsByCategory(Long categoryId) {
        categoryService.getCategoryById(categoryId); // validate category exists
        return productRepository.findByCategoryIdAndActiveTrueOrderByDisplayOrderAsc(categoryId);
    }

    public List<Product> getAllProductsByCategory(Long categoryId) {
        categoryService.getCategoryById(categoryId);
        return productRepository.findByCategoryId(categoryId);
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Product not found with ID: " + id));
    }

    public Product createProduct(ProductRequest request) {
        Category category = categoryService.getCategoryById(request.getCategoryId());
        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setValidity(request.getValidity());
        product.setDataSize(request.getDataSize());
        product.setCategory(category);
        product.setDisplayOrder(request.getDisplayOrder());
        product.setActive(request.isActive());
        return productRepository.save(product);
    }

    public Product updateProduct(Long id, ProductRequest request) {
        Product existing = getProductById(id);
        Category category = categoryService.getCategoryById(request.getCategoryId());
        existing.setName(request.getName());
        existing.setDescription(request.getDescription());
        existing.setPrice(request.getPrice());
        existing.setValidity(request.getValidity());
        existing.setDataSize(request.getDataSize());
        existing.setCategory(category);
        existing.setDisplayOrder(request.getDisplayOrder());
        existing.setActive(request.isActive());
        return productRepository.save(existing);
    }

    public void deleteProduct(Long id) {
        productRepository.delete(getProductById(id));
    }
}
