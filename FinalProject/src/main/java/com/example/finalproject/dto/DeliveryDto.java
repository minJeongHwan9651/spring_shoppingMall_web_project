package com.example.finalproject.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@ToString
public class DeliveryDto {
    private Long id;
    private Long memberId;
    private Long trackingNumber;
    private String address;
    private String status;
}
