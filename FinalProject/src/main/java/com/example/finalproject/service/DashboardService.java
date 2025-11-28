package com.example.finalproject.service;

import com.example.finalproject.dto.DailyMetricsDto;
import com.example.finalproject.exception.GlobalExceptionHandler;
import com.example.finalproject.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final MemberRepository memberRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final QnaRepository qnaRepository; // 문의 레포지토리 등등

    public DailyMetricsDto getDailyMetrics() {
        // "오늘 00시 00분 00초" 기준점 생성
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();

        // ✅ 2. 오늘 문의 수 조회
        long todayQnaCount = qnaRepository.countByCreatedAtAfter(startOfDay);

        // ✅ 3. 에러 카운트 가져오기 (Exception Handler의 static 변수 접근)
        long errorCount = GlobalExceptionHandler.todayErrorCount.get();

        // ✅ 4. 랜덤 입고 시뮬레이션 (10 ~ 50건 사이 랜덤)
        Random random = new Random();
        Long randomStockArrival = random.nextLong(41L) + 10L; // 10 이상 50 이하

        // 1. 각 레포지토리에서 쿼리 실행 (DB가 계산해줌)
        long todaySales = orderRepository.sumTodaySales(startOfDay);
        long lowStock = productRepository.countLowStockProducts();
        long totalMembers = memberRepository.count(); // 전체 회원 수

        // 2. DTO로 포장
        return DailyMetricsDto.builder()
                .date(LocalDate.now().toString())
                .totalSales(todaySales)
                .inquiryCount(todayQnaCount)
                .errorCount(errorCount)
                .stockArrival(randomStockArrival)
                .stockDepleted(lowStock)
                .totalUsers(totalMembers)
                .build();
    }
}