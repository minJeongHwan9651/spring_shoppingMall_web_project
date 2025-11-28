package com.example.finalproject.security;

import com.example.finalproject.entity.Member;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomSocialLoginSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        Member member = userDetails.getMember();

        // ✨ 핵심: 전화번호가 없으면 "추가 정보 입력 페이지"로 납치!
        if (member.getPhone() == null || member.getPhone().isEmpty()) {
            response.sendRedirect("/member/social-register");
            return;
        }

        // 전화번호가 있으면 그냥 메인으로 통과
        response.sendRedirect("/");
    }
}