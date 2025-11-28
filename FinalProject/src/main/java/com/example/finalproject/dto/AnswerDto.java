package com.example.finalproject.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AnswerDto {
    private Long qnaId; // 어떤 질문에 대한 답변인지
    private String content; // 답변 내용
}