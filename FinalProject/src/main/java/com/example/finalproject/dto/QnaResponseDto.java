package com.example.finalproject.dto;

import com.example.finalproject.entity.Qna;
import lombok.Getter;
import java.time.format.DateTimeFormatter;

@Getter
public class QnaResponseDto {
    private Long id;
    private String name;
    private String message;
    private String formattedDate;

    // [✨ 추가해야 할 필드]
    private String email; // 이메일
    private String phone; // 전화번호

    // 답변 관련 필드
    private String answerContent;
    private String answerDate;
    private boolean hasAnswer;

    public QnaResponseDto(Qna qna) {
        this.id = qna.getId();
        this.name = qna.getName();
        this.message = qna.getMessage();
        this.formattedDate = qna.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        // [✨ Entity에서 값 가져오기]
        this.email = qna.getEmail();
        this.phone = qna.getPhoneNumber(); // Entity 필드명이 phoneNumber라면 이걸 가져와서 phone에 넣습니다.

        if (qna.getAnswer() != null) {
            this.hasAnswer = true;
            this.answerContent = qna.getAnswer().getContent();
            this.answerDate = qna.getAnswer().getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        } else {
            this.hasAnswer = false;
        }
    }
}