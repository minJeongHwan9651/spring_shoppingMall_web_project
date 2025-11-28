package com.example.finalproject.dto;

import com.example.finalproject.entity.Cart;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CartDetailDto {
    private Long cartId;       // 장바구니 ID (삭제할 때 필요)
    private Long productId;    // 상품 ID (링크 걸 때 필요)
    private String productName;
    private int price;         // 상품 1개 가격
    private Long quantity;      // 담은 수량
    private String imageUrl;

    // 장바구니 항목 하나의 총 가격 (가격 * 수량)
    public int getTotalPrice() {
        return (int) (price * quantity);
    }

    public static CartDetailDto fromEntity(Cart cart) {
        CartDetailDto dto = new CartDetailDto();
        dto.setCartId(cart.getId());
        dto.setProductId(cart.getProduct().getId());
        dto.setProductName(cart.getProduct().getName());
        // Product의 price가 Double이라면 int로 형변환하거나 Double 유지
        dto.setPrice(cart.getProduct().getPrice().intValue());
        dto.setQuantity(cart.getQuantity());
        dto.setImageUrl(cart.getProduct().getImageUrl());
        return dto;
    }
}