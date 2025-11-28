package com.example.finalproject.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@ToString
public class PaymentDto {
    private Long id;
    private Long orderId;
    private String method;
    private String status;
    private LocalDateTime paidAt;
}
