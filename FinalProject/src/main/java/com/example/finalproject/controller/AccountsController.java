package com.example.finalproject.controller;

import com.example.finalproject.dto.MemberDto;
import com.example.finalproject.dto.OrderDto;
import com.example.finalproject.dto.PasswordChangeDto;
import com.example.finalproject.entity.Member;
import com.example.finalproject.security.CustomUserDetails;
import com.example.finalproject.service.MemberService;
import com.example.finalproject.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class AccountsController {
    @Autowired
    private MemberService memberService;
    @Autowired
    private OrderService orderService;

    @GetMapping("/account")
    public String accountDashBoard(Model model, @AuthenticationPrincipal CustomUserDetails userDetails) {
        if (userDetails == null) {
            return "redirect:/member/login";
        }
        Long memberId = userDetails.getMember().getId();

        MemberDto memberDto = memberService.getMemberProfile(memberId);

        // 3. 뷰에는 DTO만 전달합니다.
        model.addAttribute("member", memberDto);
        model.addAttribute("menuDashboard", true); // 대시보드 메뉴 활성화

        return "/accounts/account-dashboard";
    }

    @GetMapping("/account/profile")
    public String profile(Model model, @AuthenticationPrincipal CustomUserDetails userDetails) {
        Long memberId = userDetails.getMember().getId();
        MemberDto memberDto = memberService.getMemberProfile(memberId);
        model.addAttribute("member", memberDto);
        model.addAttribute("menuProfile", true); // 프로필 메뉴 활성화
        return "/accounts/account-profile";
    }

    @GetMapping("/account/edit")
    public String editProfile(Model model, @AuthenticationPrincipal CustomUserDetails userDetails) {
        Long memberId = userDetails.getMember().getId();
        MemberDto memberDto = memberService.getMemberProfile(memberId);
        model.addAttribute("member", memberDto);
        model.addAttribute("menuEditProfile", true); // 수정 메뉴 활성화
        return "/accounts/account-edit-profile";
    }

    @PostMapping("/account/edit")
    public String saveEditProfile(MemberDto memberDto, @AuthenticationPrincipal CustomUserDetails userDetails, RedirectAttributes redirectAttributes) {
        Long memberId = userDetails.getMember().getId();
        memberService.UpdateMember(memberId, memberDto);
        // 2. 리다이렉트 후 딱 한 번만 사용할 메시지 저장
        redirectAttributes.addFlashAttribute("successMessage", "회원 정보가 성공적으로 수정되었습니다!");

        // 3. 수정된 결과를 확인할 수 있는 '프로필 페이지'로 리다이렉트
        return "redirect:/account/profile";
    }

    @PostMapping("/account/change-password")
    public String ChangePassword(RedirectAttributes redirectAttributes,
                                 PasswordChangeDto passwordDto,
                                 @AuthenticationPrincipal CustomUserDetails userDetails) {
        try{
            Long memberId = userDetails.getMember().getId();
            memberService.changePassword(memberId, passwordDto);
            redirectAttributes.addFlashAttribute("successMessage", "비밀번호가 성공적으로 변경되었습니다.");

        } catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/account/edit";
    }

    @GetMapping("/account/saved-address")
    public String savedAddressPage(Model model, @AuthenticationPrincipal CustomUserDetails userDetails) {
        Long memberId = userDetails.getMember().getId();
        MemberDto memberDto = memberService.getMemberProfile(memberId);

        model.addAttribute("member", memberDto);
        model.addAttribute("menuAddress", true); // 사이드바 활성화

        return "accounts/account-saved-address";
    }

    // 2. 주소 업데이트 처리 (POST)
    @PostMapping("/account/address/update")
    public String updateAddress(String address,
                                @AuthenticationPrincipal CustomUserDetails userDetails,
                                RedirectAttributes redirectAttributes) {
        Long memberId = userDetails.getMember().getId();

        // 서비스 호출 (기존 UpdateMember를 쓰거나, updateAddress 메서드 신설)
        memberService.updateAddressOnly(memberId, address);

        redirectAttributes.addFlashAttribute("successMessage", "배송지가 저장되었습니다.");
        return "redirect:/account/saved-address";
    }

    @GetMapping("/account/orders")
    public String myOrdersPage(Model model, @AuthenticationPrincipal CustomUserDetails userDetails) {
        if (userDetails == null) return "redirect:/member/login";

        Long memberId = userDetails.getMember().getId();

        // 1. 서비스에서 주문 내역 가져오기
        List<OrderDto> myOrders = orderService.findOrdersByMemberId(memberId);

        // 2. 모델에 담기 (View에서 {{#orders}}로 사용)
        model.addAttribute("orders", myOrders);

        // 3. 사이드바 메뉴 활성화
        model.addAttribute("menuOrders", true);

        return "accounts/account-orders";
    }
}
