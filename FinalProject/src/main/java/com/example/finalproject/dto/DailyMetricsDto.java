package com.example.finalproject.dto;

import lombok.*;


@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder
public class DailyMetricsDto {
    private String date;
    private Long totalSales;      // 매출
    private Long inquiryCount;     // 문의 개수
    private Long errorCount;       // 오류 건수 (시스템 로그 테이블 조회)
    private Long stockArrival;     // 입고 확인
    private Long stockDepleted;    // 재고 소진 상품 수
    private Long totalUsers;       // 총 사용자 수
}
