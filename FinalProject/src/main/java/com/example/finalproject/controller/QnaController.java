package com.example.finalproject.controller;

import com.example.finalproject.dto.MemberDto;
import com.example.finalproject.dto.QnaDto;
import com.example.finalproject.dto.QnaResponseDto;
import com.example.finalproject.security.CustomUserDetails;
import com.example.finalproject.service.MemberService;
import com.example.finalproject.service.QnaService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class QnaController {

    private final QnaService qnaService;
    private final MemberService memberService;

    // 1. 문의 작성 페이지
    @GetMapping("/contact-us")
    public String showContactForm(Model model, @AuthenticationPrincipal CustomUserDetails userDetails) {
        if (userDetails != null) {
            // 2. 세션에 있는 정보에서 'ID'만 쏙 뽑아냅니다.
            Long memberId = userDetails.getMember().getId();

            // 3. 서비스에게 "이 ID 가진 사람 정보(DTO) 가져와"라고 시킵니다.
            MemberDto memberDto = memberService.getMemberProfile(memberId);

            // 4. 화면으로 전달
            model.addAttribute("member", memberDto);
        }
        return "contact/contact-us";
    }

    // 2. 문의 저장 (DTO 사용)
    // 기존 @RequestParam 4개 받던 것을 -> @ModelAttribute QnaDto 하나로 변경
    @PostMapping("/contact-us")
    public String submitContactForm(@ModelAttribute QnaDto qnaDto) {
        qnaService.saveQna(qnaDto);
        return "redirect:/contact-us/list";
    }

    // 3. QnA 목록 조회
    @GetMapping("/contact-us/list")
    public String showQnaList(Model model) {
        // 서비스가 이제 DTO 리스트를 줍니다.
        List<QnaResponseDto> qnaList = qnaService.getAllQnaList();
        model.addAttribute("qnaList", qnaList);

        return "contact/contact-list";
    }

    // 4. 답변 확인 (상세 페이지)
    @GetMapping("/contact-us/answer/{id}")
    public String showQnaDetail(@PathVariable Long id, Model model) {
        // ID로 조회해서 DTO를 가져옴
        QnaResponseDto qnaDetail = qnaService.getQnaDetail(id);
        model.addAttribute("qna", qnaDetail);

        return "contact/contact-detail";
    }
}