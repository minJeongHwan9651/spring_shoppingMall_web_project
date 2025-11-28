package com.example.finalproject.dto;

import com.example.finalproject.entity.Product;
import lombok.*;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
public class ProductDto {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private String imageUrl;
    private Long stock;
    private Long categoryId;
    private String createdAt;

    public static ProductDto EntityToDto(Product product) {
        // 날짜 포맷팅 로직 추가
        String formattedCreatedAt = null;
        if (product.getCreatedAt() != null) {
            formattedCreatedAt = product.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        }

        return new ProductDto(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getImageUrl(),
                product.getStock(),
                product.getCategory().getId(),
                formattedCreatedAt
        );

    }
}
