package com.example.finalproject.dto;

import com.example.finalproject.entity.Qna;
import lombok.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class QnaDto {
    private Long id;
    private String name;
    private String email;
    private String phoneNumber;
    private String message;
    private LocalDateTime createdAt;

    public String getFormattedDate() {
        if (createdAt == null) {
            return ""; // 날짜가 없으면 빈칸 출력
        }
        // 원하는 포맷으로 변경 (yyyy-MM-dd -> 2025-11-26)
        return createdAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

    public Qna toEntity() {
        Qna qna = new Qna();
        qna.setName(this.name);
        qna.setEmail(this.email);
        qna.setPhoneNumber(this.phoneNumber);
        qna.setMessage(this.message);
        return qna;
    }

    public static QnaDto createQnaDto(Qna qna) {
        return new QnaDto(
                qna.getId(),
                qna.getName(),
                qna.getEmail(),
                qna.getPhoneNumber(),
                qna.getMessage(),
                qna.getCreatedAt()
        );
    }
}
