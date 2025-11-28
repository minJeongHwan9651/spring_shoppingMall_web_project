package com.example.finalproject.service;

import com.example.finalproject.constant.OrderStatus;
import com.example.finalproject.dto.OrderDto;
import com.example.finalproject.entity.*;
import com.example.finalproject.repository.CartRepository;
import com.example.finalproject.repository.MemberRepository;
import com.example.finalproject.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private CartRepository cartRepository;
    @Autowired
    private MemberRepository memberRepository;

    // 1. 주문 목록 조회 (DTO 변환 로직은 DTO 내부 메서드 사용)
    @Transactional(readOnly = true)
    public List<OrderDto> findOrdersByMemberId(Long memberId) {
        return orderRepository.findByMemberIdOrderByOrderDateDesc(memberId).stream()
                .map(OrderDto::fromEntity)
                .collect(Collectors.toList());
    }

    // 2. 주문 취소 (사용자 액션)
    @Transactional
    public void cancelOrder(Long orderId, Long memberId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("주문이 존재하지 않습니다."));

        // 내 주문인지 확인
        if (!order.getMember().getId().equals(memberId)) {
            throw new SecurityException("권한이 없습니다.");
        }

        // 이미 배송 중이거나 완료된 경우 취소 불가
        if (order.getStatus() != OrderStatus.PAID) {
            throw new IllegalStateException("이미 배송이 시작되어 취소할 수 없습니다.");
        }

        // 1. 주문 상태 변경
        order.setStatus(OrderStatus.CANCELLED);

        // 2. [✨ 추가된 부분] 재고 복구
        // 주문에 포함된 모든 상품(OrderItem)을 돌면서 수량을 다시 채워넣습니다.
        for (OrderItem item : order.getOrderItems()) {
            Product product = item.getProduct();
            product.addStock(item.getQuantity());
        }
    }

    // 3. 반품 요청 (사용자 액션)
    @Transactional
    public void returnOrder(Long orderId, Long memberId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("주문이 존재하지 않습니다."));

        if (!order.getMember().getId().equals(memberId)) {
            throw new SecurityException("권한이 없습니다.");
        }

        if (order.getStatus() != OrderStatus.DELIVERED) {
            throw new IllegalStateException("배송 완료된 상품만 반품할 수 있습니다.");
        }

        order.setStatus(OrderStatus.RETURNED);
        for (OrderItem item : order.getOrderItems()) {
            item.getProduct().addStock(item.getQuantity());
        }
    }

    @Transactional
    public void placeOrderFromCart(Long memberId) {
        // 1. 회원 조회
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("회원 없음"));

        // 2. 장바구니 목록 조회
        List<Cart> cartList = cartRepository.findByMemberId(memberId);
        if (cartList.isEmpty()) {
            throw new IllegalStateException("장바구니가 비어있습니다.");
        }

        // 3. 주문(Order) 생성
        Order order = new Order();
        order.setMember(member);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(OrderStatus.PAID);

        BigDecimal totalOrderPrice = BigDecimal.ZERO;

        // 4. 주문 상세(OrderItem) 생성 및 연결
        for (Cart cart : cartList) {
            Product product = cart.getProduct(); // 상품 가져오기

            // [✨ 추가된 부분] 재고 감소 시도
            // 만약 재고가 부족하면 여기서 예외가 터지고, 전체 주문이 롤백됩니다.
            product.removeStock(cart.getQuantity().intValue());

            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setQuantity(cart.getQuantity().intValue());
            orderItem.setPrice(product.getPrice());

            orderItem.setOrder(order);
            order.getOrderItems().add(orderItem);

            BigDecimal itemTotal = orderItem.getPrice().multiply(BigDecimal.valueOf(orderItem.getQuantity()));

            totalOrderPrice = totalOrderPrice.add(itemTotal);
        }

        order.setTotalPrice(totalOrderPrice);

        // 5. 주문 저장
        // CascadeType.ALL 덕분에 orderItems 리스트에 들어있는 애들도 같이 저장됨!
        orderRepository.save(order);

        // 6. 장바구니 비우기
        cartRepository.deleteByMemberId(memberId);
    }

}
