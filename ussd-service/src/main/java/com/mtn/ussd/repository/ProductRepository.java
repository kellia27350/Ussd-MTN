package com.mtn.ussd.repository;

import com.mtn.ussd.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * ============================================================
 * PRODUCT REPOSITORY
 * ============================================================
 * Database gateway for the products table.
 * ============================================================
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Get all ACTIVE products for a specific category, sorted by order.
     * This is shown when a user picks a category in the USSD menu.
     * SQL: SELECT * FROM products
     *      WHERE category_id = ? AND active = true
     *      ORDER BY display_order ASC
     */
    List<Product> findByCategoryIdAndActiveTrueOrderByDisplayOrderAsc(Long categoryId);

    /**
     * Get all products (active or not) for a category.
     * Used by the admin to see all products including disabled ones.
     */
    List<Product> findByCategoryId(Long categoryId);
}
