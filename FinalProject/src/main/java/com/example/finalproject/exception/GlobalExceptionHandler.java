package com.example.finalproject.exception;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;

@ControllerAdvice // 모든 컨트롤러에서 발생하는 예외를 감지함
public class GlobalExceptionHandler {

    // 1. 에러 횟수를 저장할 변수 (Thread-Safe한 AtomicInteger 사용)
    public static final AtomicInteger todayErrorCount = new AtomicInteger(0);

    // 날짜가 바뀌면 초기화하기 위한 날짜 변수
    private static LocalDate lastResetDate = LocalDate.now();

    // 1. 재고 부족 예외 처리 (우리가 만든 Custom Exception)
    @ExceptionHandler(OutOfStockException.class)
    public String handleOutOfStockException(OutOfStockException e, Model model) {
        model.addAttribute("errorMessage", e.getMessage());
        return "common/error"; // 에러 페이지 (error.mustache)로 이동
    }

    // 2. 잘못된 요청 예외 처리 (IllegalArgumentException)
    // 예: 없는 상품 ID 조회, 잘못된 파라미터 등
    @ExceptionHandler(IllegalArgumentException.class)
    public String handleIllegalArgumentException(IllegalArgumentException e, Model model) {
        model.addAttribute("errorMessage", "잘못된 요청입니다: " + e.getMessage());
        return "common/error";
    }

    // 3. 그 외 모든 알 수 없는 예외 처리 (최후의 보루)
    @ExceptionHandler(Exception.class)
    public String handleAllException(Exception e, Model model) {
        // 2. 날짜가 바뀌었으면 카운터 0으로 초기화
        if (!LocalDate.now().equals(lastResetDate)) {
            todayErrorCount.set(0);
            lastResetDate = LocalDate.now();
        }
        // 3. 에러 발생 시 카운트 +1
        todayErrorCount.incrementAndGet();

        e.printStackTrace(); // 서버 로그에는 에러 내용을 남김
        model.addAttribute("errorMessage", "알 수 없는 오류가 발생했습니다. 관리자에게 문의하세요.");
        return "common/error";
    }
}