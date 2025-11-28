package com.example.finalproject.dto;

import com.example.finalproject.constant.OrderStatus;
import com.example.finalproject.entity.Order;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Getter @Setter
public class OrderDto {
    private Long id;
    private BigDecimal totalPrice;
    private String orderDate;
    private OrderStatus status; // Enum 타입
    private List<OrderItemDto> orderItems; // 뷰 출력을 위한 상품 리스트

    // 뷰에서 버튼 노출 여부를 결정하는 플래그
    private boolean isCancellable; // 취소 가능 여부
    private boolean isReturnable;  // 반품 가능 여부

    public static OrderDto fromEntity(Order order) {
        OrderDto dto = new OrderDto();
        dto.setId(order.getId());
        dto.setTotalPrice(order.getTotalPrice());
        dto.setOrderDate(order.getOrderDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        dto.setStatus(order.getStatus());

        // OrderItem -> OrderItemDto 변환
        dto.setOrderItems(order.getOrderItems().stream()
                .map(OrderItemDto::fromEntity)
                .collect(Collectors.toList()));

        // 상태에 따른 버튼 활성화 로직
        // 예: "결제 완료" 상태일 때만 취소 가능
        dto.setCancellable(order.getStatus() == OrderStatus.PAID);
        // 예: "배송 완료" 상태일 때만 반품 가능
        dto.setReturnable(order.getStatus() == OrderStatus.DELIVERED);

        return dto;
    }
}
