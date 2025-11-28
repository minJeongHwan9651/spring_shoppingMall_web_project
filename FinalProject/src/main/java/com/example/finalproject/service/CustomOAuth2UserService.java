package com.example.finalproject.service;

import com.example.finalproject.entity.Member;
import com.example.finalproject.repository.MemberRepository;
import com.example.finalproject.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        // 1. 구글 서버에서 정보 가져오기
        OAuth2User oAuth2User = super.loadUser(userRequest);

        // 2. 구글인지 확인 (혹시 모르니 체크)
        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        if (!"google".equals(registrationId)) {
            throw new OAuth2AuthenticationException("현재 구글 로그인만 지원합니다.");
        }

        // 3. 데이터 추출
        Map<String, Object> attributes = oAuth2User.getAttributes();
        String email = (String) attributes.get("email");
        String name = (String) attributes.get("name");

        if (email == null) {
            throw new OAuth2AuthenticationException("구글에서 이메일을 받아올 수 없습니다.");
        }

        // 4. 회원가입 또는 업데이트
        Member member = saveOrUpdate(email, name);

        // 5. ✨ 중요: attributes도 같이 넣어줘야 나중에 컨트롤러에서 꺼내 쓸 수 있습니다.
        return new CustomUserDetails(member, attributes);
    }

    private Member saveOrUpdate(String email, String name) {
        Member member = memberRepository.findByEmail(email).orElse(null);

        if (member == null) {
            // 신규 가입
            member = new Member();
            member.setEmail(email);
            member.setUsername(name);
            member.setRole("ROLE_USER");
            member.setRegistrationDate(LocalDateTime.now());
            // 랜덤 비밀번호 (로그인 방지용)
            member.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
            member = memberRepository.save(member);
        }

        return member;
    }
}