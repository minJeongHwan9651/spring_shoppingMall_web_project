package com.example.finalproject.repository;

import com.example.finalproject.entity.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    @Query("SELECT d FROM Delivery d WHERE d.order.member.id = :memberId")
    List<Delivery> findByMemberId(Long memberId);
}
