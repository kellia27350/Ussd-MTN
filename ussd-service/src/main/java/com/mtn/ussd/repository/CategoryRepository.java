package com.mtn.ussd.repository;

import com.mtn.ussd.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * ============================================================
 * CATEGORY REPOSITORY
 * ============================================================
 * Database gateway for the categories table.
 * Spring automatically implements all these methods — we just
 * write the method names and it does the rest.
 * ============================================================
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /**
     * Get all ACTIVE categories, sorted by displayOrder.
     * This is what the USSD menu shows the user.
     * SQL: SELECT * FROM categories WHERE active = true ORDER BY display_order ASC
     */
    List<Category> findByActiveTrueOrderByDisplayOrderAsc();

    /**
     * Check if a category with this name already exists.
     * Used to prevent duplicate category names.
     */
    boolean existsByName(String name);
}
