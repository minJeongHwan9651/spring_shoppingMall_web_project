package com.example.finalproject.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PasswordChangeDto {
    private String oldPassword;     // 현재 비밀번호 (확인용)
    private String newPassword;     // 새 비밀번호
    private String confirmPassword; // 새 비밀번호 확인
}