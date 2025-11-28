package com.example.finalproject.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 1. 현재 프로젝트의 루트 경로를 가져옴 (예: C:\MyProject 또는 /Users/me/MyProject)
        String projectPath = System.getProperty("user.dir");

        // 2. "file:///프로젝트경로/uploads/" 를 리소스 위치로 등록
        // 브라우저에서 http://localhost:8080/uploads/이미지.jpg 로 접근 가능하게 함
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:///" + projectPath + "/uploads/");
    }
}