package com.example.finalproject.repository;

import com.example.finalproject.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {
    Optional<Member> findByEmail(String email);

    // 오늘 가입한 회원 수
    @Query("SELECT COUNT(m) FROM Member m WHERE m.registrationDate >= :startOfDay")
    long countNewMembers(@Param("startOfDay") LocalDateTime startOfDay);
}
