package com.example.finalproject.entity;

import com.example.finalproject.constant.OrderStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = "orderItems") // 순환 참조 방지
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY) // 성능 최적화
    @JoinColumn(name = "member_id")
    private Member member;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;

    private LocalDateTime orderDate;

    @Enumerated(EnumType.STRING) // DB에 문자열("PAID", "SHIPPING"...)로 저장
    private OrderStatus status;


    // [ ✨ 추가된 부분 ] 주문 상품 리스트 (1:N 관계)
    // mappedBy: OrderItem 엔티티에 있는 필드명("order")
    // cascade: Order 저장/삭제 시 OrderItem도 같이 처리
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> orderItems = new ArrayList<>();

    // (선택) 연관관계 편의 메서드: 리스트에 넣으면서 OrderItem에도 내 자신(this)을 넣어줌
    public void addOrderItem(OrderItem orderItem) {
        this.orderItems.add(orderItem);
        orderItem.setOrder(this);
    }
}
