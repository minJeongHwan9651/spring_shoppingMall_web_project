package com.example.finalproject.controller;

import com.example.finalproject.security.CustomUserDetails;
import com.example.finalproject.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/cart/checkout")
    public String checkout(@AuthenticationPrincipal CustomUserDetails userDetails,
                           RedirectAttributes redirectAttributes) {

        if (userDetails == null) return "redirect:/member/login";

        try {
            Long memberId = userDetails.getMember().getId();

            // 서비스 호출 (주문 생성 -> 장바구니 비우기)
            orderService.placeOrderFromCart(memberId);

            redirectAttributes.addFlashAttribute("successMessage", "주문이 완료되었습니다!");

            // 주문 완료 후 '주문 내역' 페이지로 이동
            return "redirect:/account/orders";

        } catch (IllegalStateException e) {
            // 장바구니가 비어있는 경우 등
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/cart";
        }
    }

    // 주문 취소 요청
    @PostMapping("/account/orders/cancel")
    public String cancelOrder(@RequestParam("orderId") Long orderId,
                              @AuthenticationPrincipal CustomUserDetails userDetails,
                              RedirectAttributes redirectAttributes) {
        try {
            orderService.cancelOrder(orderId, userDetails.getMember().getId());
            redirectAttributes.addFlashAttribute("successMessage", "주문이 취소되었습니다.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/account/orders";
    }

    // 반품 요청
    @PostMapping("/account/orders/return")
    public String returnOrder(@RequestParam("orderId") Long orderId,
                              @AuthenticationPrincipal CustomUserDetails userDetails,
                              RedirectAttributes redirectAttributes) {
        try {
            orderService.returnOrder(orderId, userDetails.getMember().getId());
            redirectAttributes.addFlashAttribute("successMessage", "반품 처리가 완료되었습니다.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/account/orders";
    }
}