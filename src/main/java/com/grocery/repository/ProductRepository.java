package com.grocery.repository;

import com.grocery.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Get all products by category
    List<Product> findByCategory(String category);

    // Search products by name (case insensitive)
    List<Product> findByNameContainingIgnoreCase(String name);

    // Get products with stock available
    List<Product> findByStockQuantityGreaterThan(Integer stock);
}