package com.example.finalproject.dto;

import com.example.finalproject.entity.Wishlist;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WishlistDto {
    private Long id;           // 위시리스트 PK (삭제할 때 필요)
    private Long productId;    // 상품 PK (장바구니 담을 때 필요)
    private String productName;
    private BigDecimal price;
    private String imageUrl;

    public static WishlistDto fromEntity(Wishlist wishlist) {
        return WishlistDto.builder()
                .id(wishlist.getId())
                .productId(wishlist.getProduct().getId())
                .productName(wishlist.getProduct().getName())
                .price(wishlist.getProduct().getPrice())
                .imageUrl(wishlist.getProduct().getImageUrl())
                .build();
    }
}