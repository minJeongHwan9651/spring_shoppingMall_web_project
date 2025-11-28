package com.example.finalproject.dto;

import com.example.finalproject.entity.Member;
import lombok.*;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@ToString
@Setter
public class MemberDto {
    private Long id;
    private String username;
    private String email;
    private String password;
    private String phone;
    private String role;
    private String address;
    private LocalDateTime registrationDate;

    public static MemberDto createMemberDto(Member member) {
        return new MemberDto(
                member.getId(),
                member.getUsername(),
                member.getEmail(),
                member.getPassword(),
                member.getPhone(),
                member.getRole(),
                member.getAddress(),
                member.getRegistrationDate()
        );
    }
}
