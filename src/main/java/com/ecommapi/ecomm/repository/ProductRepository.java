package com.ecommapi.ecomm.repository;

import com.ecommapi.ecomm.entity.Product;
import com.ecommapi.ecomm.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findBySku(String sku);
    List<Product> findByNameContainingIgnoreCase(String name);
    List<Product> findByCategory(Category category);
    List<Product> findByIsActiveTrue();
    List<Product> findByIsActiveTrueAndCategory(Category category);
    
    @Query("SELECT p FROM Product p WHERE p.isActive = true AND p.stockQuantity > 0 ORDER BY p.id DESC LIMIT 10")
    List<Product> findTopNewProducts();
}
