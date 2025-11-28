package com.example.finalproject.repository;

import com.example.finalproject.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    @Query("SELECT p FROM Payment p WHERE p.order.member.id = :memberId")
    List<Payment> findAllByMemberId(Long memberId);

}
