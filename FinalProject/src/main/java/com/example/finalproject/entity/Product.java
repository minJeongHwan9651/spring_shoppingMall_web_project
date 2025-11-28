package com.example.finalproject.entity;

import com.example.finalproject.exception.OutOfStockException;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String description;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
    private String imageUrl;
    private Long stock;

    // [1] 재고 증가 (주문 취소/반품 시)
    public void addStock(int quantity) {
        this.stock += quantity;
    }

    // [2] 재고 감소 (주문 시)
    public void removeStock(int quantity) {
        long restStock = this.stock - quantity;

        if (restStock < 0) {
            throw new OutOfStockException("상품의 재고가 부족합니다. (현재 재고: " + this.stock + ")");
        }
        this.stock = restStock;
    }

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}
