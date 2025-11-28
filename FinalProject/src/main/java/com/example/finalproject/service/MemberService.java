package com.example.finalproject.service;

import com.example.finalproject.dto.MemberDto;
import com.example.finalproject.dto.PasswordChangeDto;
import com.example.finalproject.entity.Member;
import com.example.finalproject.repository.MemberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MemberService {
    @Autowired
    private MemberRepository memberRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;


    public MemberDto registerNewMember(MemberDto memberDto) {
        // 1. 이메일 중복 여부 확인
        if (memberRepository.findByEmail(memberDto.getEmail()).isPresent()) {
            // .isPresent() : DB에 해당 이메일이 이미 존재한다면
            throw new IllegalStateException("이미 가입된 이메일입니다.");
        }
        // 2. Member 엔티티 생성 및 데이터 설정
        Member newMember = new Member();
        newMember.setUsername(memberDto.getUsername());
        newMember.setPhone(memberDto.getPhone());
        newMember.setEmail(memberDto.getEmail());
        newMember.setRegistrationDate(LocalDateTime.now());

        // 3. 비밀번호 암호화 [cite: 78]
        newMember.setPassword(passwordEncoder.encode(memberDto.getPassword()));

        // 4. 멤버의 역할 설정
        newMember.setRole("ROLE_USER");

        Member savedMember = memberRepository.save(newMember);
        return MemberDto.createMemberDto(savedMember);
    }

    @Transactional
    public void UpdatePassword(String email, String newPassword) {
        Member member = memberRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("가입되지 않은 이메일입니다."));
        String encodedPassword = passwordEncoder.encode(newPassword);
        member.setPassword(encodedPassword);
        memberRepository.save(member);
    }

    @Transactional(readOnly = true) // 조회 전용이므로 readOnly 추천
    public MemberDto getMemberProfile(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("회원이 존재하지 않습니다."));

        // Entity -> DTO 변환
        return MemberDto.createMemberDto(member);
    }

    public void UpdateMember(Long memberId, MemberDto memberDto) {
        Member member = memberRepository.findById(memberId).orElse(null);
        if (member == null) {
            throw new IllegalStateException("회원이 존재하지 않습니다.");
        }
        member.setUsername(memberDto.getUsername());
        member.setPhone(memberDto.getPhone());
        member.setAddress(memberDto.getAddress());
    }

    @Transactional
    public void changePassword(Long memberId, PasswordChangeDto dto) {
        // 1. 회원 조회
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("회원이 존재하지 않습니다."));

        // 2. 현재 비밀번호 확인 (DB에 있는 암호화된 비번 vs 입력한 비번)
        // passwordEncoder.matches(입력받은것, DB에있는것)
        if (!passwordEncoder.matches(dto.getOldPassword(), member.getPassword())) {
            throw new IllegalArgumentException("현재 비밀번호가 일치하지 않습니다.");
        }

        // 3. 새 비밀번호 확인 (New vs Confirm)
        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("새 비밀번호가 일치하지 않습니다.");
        }

        // 4. 새 비밀번호 암호화 및 저장
        member.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        // (Transactional 덕분에 save 호출 안 해도 자동 반영됨)
    }

    @Transactional
    public void updateAddressOnly(Long memberId, String newAddress) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("회원 없음"));

        member.setAddress(newAddress); // 주소만 변경 (Dirty Checking)
    }

    @Transactional
    public void updatePhoneOnly(Long id, String phone) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("회원 없음"));
        member.setPhone(phone); // 주소만 변경 (Dirty Checking)
    }

    // [추가] 관리자용: 모든 회원 조회
    @Transactional(readOnly = true)
    public List<MemberDto> findAllMembers() {
        List<Member> members = memberRepository.findAll();
        return members.stream()
                .map(MemberDto::createMemberDto)
                .collect(Collectors.toList());
    }

    // [추가] 관리자용: 회원 정보 강제 수정 (권한 변경 등)
    @Transactional
    public void updateMemberByAdmin(Long id, MemberDto memberDto) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("해당 회원이 존재하지 않습니다."));
        member.setUsername(memberDto.getUsername());
        member.setPhone(memberDto.getPhone());
        member.setRole(memberDto.getRole());
    }

    // [추가] 관리자용: 회원 강제 탈퇴
    @Transactional
    public void deleteMember(Long id) {
        memberRepository.deleteById(id);
    }

}
