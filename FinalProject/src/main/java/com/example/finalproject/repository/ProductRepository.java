package com.example.finalproject.repository;

import com.example.finalproject.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByCategoryId(Long categoryId);
    // 최신순으로 상위 8개만 조회 (메인 페이지용)
    List<Product> findTop8ByOrderByCreatedAtDesc();
    List<Product> findTop8ByCategoryIdOrderByCreatedAtDesc(Long categoryId);

    @Query("SELECT COUNT(p) FROM Product p WHERE p.stock <= 3")
    int countLowStockProducts();
}
