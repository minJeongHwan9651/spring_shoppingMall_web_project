package com.example.finalproject.controller;

import com.example.finalproject.dto.WishlistDto;
import com.example.finalproject.security.CustomUserDetails;
import com.example.finalproject.service.WishlistService;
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
public class WishlistController {

    private final WishlistService wishlistService;

    // 1. 위시리스트 페이지 보여주기
    @GetMapping("/wishlist")
    public String wishlistPage(Model model, @AuthenticationPrincipal CustomUserDetails userDetails) {
        if (userDetails == null) return "redirect:/member/login";

        Long memberId = userDetails.getMember().getId();
        List<WishlistDto> wishlistItems = wishlistService.getMyWishlist(memberId);

        model.addAttribute("wishlistItems", wishlistItems);
        return "shoppings/wishlist";
    }

    // 2. 위시리스트 추가 (상품 상세페이지 등에서 호출)
    @PostMapping("/wishlist/add/{productId}")
    public String addWishlist(@PathVariable Long productId,
                              @AuthenticationPrincipal CustomUserDetails userDetails) {
        if (userDetails == null) return "redirect:/member/login";

        wishlistService.addWishlist(userDetails.getMember().getId(), productId);
        return "redirect:/wishlist";
    }

    // 3. 위시리스트 삭제
    @GetMapping("/wishlist/delete/{id}")
    public String deleteWishlist(@PathVariable Long id) {
        wishlistService.deleteWishlist(id);
        return "redirect:/wishlist";
    }
}