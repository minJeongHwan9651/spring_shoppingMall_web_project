package com.example.finalproject.dto;

import com.example.finalproject.entity.OrderItem;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class OrderItemDto {
    private Long id;
    private Long orderId;
    private Long productId;
    private Long quantity; // Long or int (엔티티와 타입 맞춰주세요)
    private BigDecimal price;

    private String productName; // 상품명
    private String imageUrl;    // [추가] Mustache에서 {{imageUrl}}로 쓸 필드

    public static OrderItemDto fromEntity(OrderItem orderItem) {
        OrderItemDto dto = new OrderItemDto();

        dto.setId(orderItem.getId());
        // dto.setOrderId(orderItem.getOrder().getId()); // 필요하다면 추가
        dto.setProductId(orderItem.getProduct().getId());
        dto.setQuantity((long) orderItem.getQuantity()); // int -> Long 변환 필요 시
        dto.setPrice(orderItem.getPrice());

        // [중요] Product 엔티티에서 정보를 가져와 DTO에 넣습니다.
        dto.setProductName(orderItem.getProduct().getName());

        // 여기서 Product의 이미지를 가져옵니다.
        // 만약 이미지가 없을(null) 경우를 대비해 기본 이미지를 넣을 수도 있습니다.
        if (orderItem.getProduct().getImageUrl() != null) {
            dto.setImageUrl(orderItem.getProduct().getImageUrl());
        } else {
            dto.setImageUrl("https://via.placeholder.com/120"); // 이미지가 없을 때 기본 이미지
        }

        return dto;
    }
}
