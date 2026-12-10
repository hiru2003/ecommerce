package com.ecommerce.repository;

import com.ecommerce.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Search products by name containing keyword (case-insensitive) with pagination & sorting
    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);

    // Filter products by category ID with pagination & sorting
    Page<Product> findByCategoryId(Long categoryId, Pageable pageable);
}
