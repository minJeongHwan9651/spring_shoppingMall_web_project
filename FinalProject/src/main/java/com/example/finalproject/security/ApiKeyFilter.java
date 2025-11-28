package com.example.finalproject.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

// ✨ 우리가 직접 만드는 보안 필터입니다.
public class ApiKeyFilter extends OncePerRequestFilter {

    private final String expectedApiKey;

    public ApiKeyFilter(String expectedApiKey) {
        this.expectedApiKey = expectedApiKey;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();

        // 1. "/api/admin/"으로 시작하는 주소만 검사합니다. (나머지는 통과)
        if (!path.startsWith("/api/admin/")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2. 헤더에서 키를 꺼내서 비교합니다.
        String requestApiKey = request.getHeader("X-API-KEY");

        if (expectedApiKey.equals(requestApiKey)) {
            // 키가 맞으면 통과!
            filterChain.doFilter(request, response);
        } else {
            // 틀리면 여기서 멈추고 에러 메시지 전송
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401 에러
            response.getWriter().write("Unauthorized: Invalid API Key");
        }
    }
}