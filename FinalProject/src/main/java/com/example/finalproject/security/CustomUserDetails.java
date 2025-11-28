package com.example.finalproject.security; // 패키지명은 상황에 맞게

import com.example.finalproject.entity.Member;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;

@Getter
public class CustomUserDetails implements UserDetails, OAuth2User {

    private final Member member; // ✨ 여기에 Member 엔티티(ID 포함)를 통째로 저장!
    private Map<String, Object> attributes; // 소셜 로그인 정보 저장소

    // 1. 일반 로그인용 생성자
    public CustomUserDetails(Member member) {
        this.member = member;
    }

    // 2. 소셜 로그인용 생성자 (Overloading)
    public CustomUserDetails(Member member, Map<String, Object> attributes) {
        this.member = member;
        this.attributes = attributes;
    }

    // --- OAuth2User 구현 메서드 ---
    @Override
    public Map<String, Object> getAttributes() {
        return attributes;
    }

    @Override
    public String getName() {
        return member.getEmail(); // 고유 식별자로 이메일 사용
    }

    // Member 엔티티의 정보를 Security가 요구하는 형태로 반환
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // ROLE_USER 등을 반환 (현재는 하드코딩 예시)
        return Collections.singleton(new SimpleGrantedAuthority("ROLE_" + member.getRole()));
    }

    @Override
    public String getPassword() {
        return member.getPassword();
    }

    @Override
    public String getUsername() {
        return member.getEmail();
    }

    // 계정 만료/잠금 여부 등은 지금은 무조건 true(사용 가능)로 설정
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return true; }
}