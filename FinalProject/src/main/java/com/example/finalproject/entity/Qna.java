package com.example.finalproject.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@EntityListeners(AuditingEntityListener.class)
public class Qna {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;       // 이름

    @Column(nullable = false)
    private String email;      // 이메일

    private String phoneNumber; // 전화번호 (Phone Number)

    @Column(columnDefinition = "TEXT", nullable = false)
    private String message;    // 메시지

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt; // 작성일시

    @OneToOne(mappedBy = "qna", fetch = FetchType.LAZY)
    private Answer answer;
}
