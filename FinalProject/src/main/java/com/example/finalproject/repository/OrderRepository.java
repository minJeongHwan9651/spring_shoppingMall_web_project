package com.example.finalproject.repository;

import com.example.finalproject.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByMemberIdOrderByOrderDateDesc(Long memberId);

    // 오늘 총 매출액 (SUM) - NULL일 경우 0 반환 처리(COALESCE)
    @Query("SELECT COALESCE(SUM(o.totalPrice), 0) FROM Order o WHERE o.orderDate >= :startOfDay AND o.status = 'PAID'")
    long sumTodaySales(@Param("startOfDay") LocalDateTime startOfDay);

    // 오늘 주문 건수
    @Query("SELECT COUNT(o) FROM Order o WHERE o.orderDate >= :startOfDay")
    long countTodayOrders(@Param("startOfDay") LocalDateTime startOfDay);
}
