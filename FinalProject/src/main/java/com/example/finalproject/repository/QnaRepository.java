package com.example.finalproject.repository;

import com.example.finalproject.entity.Qna;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface QnaRepository extends JpaRepository<Qna, Long> {
    // 작성일 기준 내림차순(최신순) 조회
    List<Qna> findAllByOrderByCreatedAtDesc();
    long countByCreatedAtAfter(LocalDateTime startOfDay);
}