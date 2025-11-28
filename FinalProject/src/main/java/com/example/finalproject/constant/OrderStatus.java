package com.example.finalproject.constant;

public enum OrderStatus {
    PAID,       // 결제 완료 (취소 가능)
    SHIPPING,   // 배송 중 (취소 불가)
    DELIVERED,  // 배송 완료 (반품 가능)
    CANCELLED,  // 주문 취소
    RETURNED    // 반품 완료
}
