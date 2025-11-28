package com.example.finalproject.controller;

import com.example.finalproject.dto.MemberDto;
import com.example.finalproject.dto.OrderDto;
import com.example.finalproject.security.CustomUserDetails;
import com.example.finalproject.service.MemberService;
import com.example.finalproject.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class MemberController {
    @Autowired
    private MemberService memberService;

    @GetMapping("/member/login")
    public String login(@RequestParam(value = "error", required = false) String error, Model model) {
        if (error != null) {
            model.addAttribute("errorMessage", "이메일 또는 비밀번호가 올바르지 않습니다.");
        }
        return "authentication/login";
    }

    @GetMapping("/member/reset_password")
    public String resetPassword() {
        return "authentication/reset-password";
    }

    @PostMapping("/member/reset_password")
    public String resetPasswordSubmit(@ModelAttribute MemberDto memberDto, RedirectAttributes redirectAttributes) {
        try{
            memberService.UpdatePassword(memberDto.getEmail(), memberDto.getPassword());
            redirectAttributes.addFlashAttribute("successMessage", "비밀번호가 성공적으로 변경되었습니다. 로그인해주세요.");
            return "redirect:/member/login";
        } catch(IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/member/reset_password";
        }
    }

    @GetMapping("/member/profile")
    public String profile(Model model, @AuthenticationPrincipal CustomUserDetails userDetails) {
        Long tempUserId = userDetails.getMember().getId();
        MemberDto memberDto = memberService.getMemberProfile(tempUserId);
        model.addAttribute("member", memberDto);
        return "member/profile";
    }

    @GetMapping("/member/register")
    public String register() {
        return "authentication/register";
    }

    @PostMapping("/member/register")
    public String processRegistration(MemberDto memberDto, RedirectAttributes redirectAttributes) {
        try {
            // 1. 서비스에 DTO를 전달하여 회원가입 로직 수행
            MemberDto saved = memberService.registerNewMember(memberDto);

        } catch (IllegalStateException e) {
            // 2. 만약 서비스에서 예외(중복 이메일 등)가 발생하면,
            //    에러 메시지를 Flash Attribute에 담아 리다이렉트
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/member/register";
        }

        // ✨ 성공 메시지를 '잠시' 저장 (리다이렉트 후 한 번만 사용 가능)
        redirectAttributes.addFlashAttribute("successMessage", "회원가입이 완료되었습니다! 로그인 해주세요.");
        return "redirect:/member/login";

    }

    @GetMapping("/member/social-register")
    public String socialRegisterPage(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        if (userDetails == null) return "redirect:/member/login";

        // 현재 로그인된 정보(이메일, 이름)를 화면에 뿌려줌
        model.addAttribute("member", MemberDto.createMemberDto(userDetails.getMember()));
        return "authentication/social-register"; // 새로 만든 파일 경로
    }

    @PostMapping("/member/social-register")
    public String socialRegisterProcess(@AuthenticationPrincipal CustomUserDetails userDetails,
                                        @RequestParam("phone") String phone,
                                        @RequestParam("address") String address) {
        // 서비스에서 전화번호 업데이트 로직 호출 (기존 update 메서드 활용)
        memberService.updateAddressOnly(userDetails.getMember().getId(), address);
        memberService.updatePhoneOnly(userDetails.getMember().getId(), phone);
        return "redirect:/"; // 저장 후 메인으로
    }
}
