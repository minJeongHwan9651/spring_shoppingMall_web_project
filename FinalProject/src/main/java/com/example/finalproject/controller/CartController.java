package com.example.finalproject.controller;

import com.example.finalproject.dto.CartDetailDto;
import com.example.finalproject.security.CustomUserDetails;
import com.example.finalproject.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    // 장바구니 페이지 보여주기
    @GetMapping("/cart")
    public String viewCart(Model model, @AuthenticationPrincipal CustomUserDetails userDetails) {
        if (userDetails == null) return "redirect:/member/login";

        Long memberId = userDetails.getMember().getId();

        // 1. 장바구니 목록 가져오기
        List<CartDetailDto> cartItems = cartService.getCartList(memberId);

        // 2. 총 금액 계산
        int bagTotal = cartItems.stream().mapToInt(CartDetailDto::getTotalPrice).sum();
        int deliveryFee = bagTotal > 500 ? 0 : 29; // 500불 이상 무료배송 예시
        int totalAmount = bagTotal + deliveryFee;

        // 3. 모델에 담기
        model.addAttribute("cartItems", cartItems);
        model.addAttribute("bagTotal", bagTotal);
        model.addAttribute("deliveryFee", deliveryFee);
        model.addAttribute("totalAmount", totalAmount);

        return "shoppings/cart"; // 템플릿 파일명 확인!
    }

    // 장바구니 삭제
    @GetMapping("/cart/delete/{cartId}")
    public String deleteCartItem(@PathVariable Long cartId) {
        cartService.deleteCartItem(cartId);
        return "redirect:/cart";
    }

    // 장바구니 추가는 /shop/{id} 페이지나 리스트에서 호출됨 (POST)
    @PostMapping("/cart/add/{productId}")
    public String addCart(@PathVariable Long productId, int quantity,
                          @AuthenticationPrincipal CustomUserDetails userDetails) {
        if (userDetails == null) return "redirect:/member/login";

        cartService.addCart(userDetails.getMember().getId(), productId, (long)quantity);
        return "redirect:/cart";
    }
}