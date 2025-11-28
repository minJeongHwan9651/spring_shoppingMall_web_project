package com.example.finalproject.api;

import com.example.finalproject.dto.DailyMetricsDto;
import com.example.finalproject.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/admin")
public class AdminApiController{
    @Autowired
    private DashboardService dashboardService; // 서비스 주입

    @GetMapping("/daily-metrics")
    public ResponseEntity<DailyMetricsDto> getDailyMetrics() {
        DailyMetricsDto metrics = dashboardService.getDailyMetrics();
        return ResponseEntity.ok(metrics);
    }
}

