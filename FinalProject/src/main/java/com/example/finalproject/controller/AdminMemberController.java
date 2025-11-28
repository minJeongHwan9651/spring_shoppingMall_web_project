package com.example.finalproject.controller;

import com.example.finalproject.dto.MemberDto;
import com.example.finalproject.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/members")
@RequiredArgsConstructor
public class AdminMemberController {

    private final MemberService memberService;

    // 1. 회원 목록 페이지
    @GetMapping
    public String listMembers(Model model) {
        List<MemberDto> members = memberService.findAllMembers();
        model.addAttribute("members", members);
        return "admin/member-list"; // 템플릿 경로: src/main/resources/templates/admin/member-list.html
    }

    // 2. 회원 상세/수정 페이지 이동
    @GetMapping("/{id}")
    public String memberDetail(@PathVariable("id") Long id, Model model) {
        MemberDto member = memberService.getMemberProfile(id);
        if (member == null) {
            return "redirect:/admin/members";
        }
        model.addAttribute("member", member);
        return "admin/member-detail"; // 템플릿 경로: src/main/resources/templates/admin/member-detail.html
    }

    // 3. 회원 정보 수정 처리 (권한 변경 등)
    @PostMapping("/{id}/update")
    public String updateMember(@PathVariable("id") Long id, @ModelAttribute MemberDto memberDto, RedirectAttributes redirectAttributes) {
        try {
            memberService.updateMemberByAdmin(id, memberDto);
            redirectAttributes.addFlashAttribute("successMessage", "회원 정보가 수정되었습니다.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "수정 중 오류가 발생했습니다.");
        }
        return "redirect:/admin/members";
    }

    // 4. 회원 강제 추방 (삭제)
    @PostMapping("/{id}/delete")
    public String deleteMember(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            memberService.deleteMember(id);
            redirectAttributes.addFlashAttribute("successMessage", "회원이 삭제되었습니다.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "삭제 중 오류가 발생했습니다.");
        }
        return "redirect:/admin/members";
    }
}