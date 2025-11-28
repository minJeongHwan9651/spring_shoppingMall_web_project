package com.example.finalproject.service;

import com.example.finalproject.dto.WishlistDto;
import com.example.finalproject.entity.Member;
import com.example.finalproject.entity.Product;
import com.example.finalproject.entity.Wishlist;
import com.example.finalproject.repository.MemberRepository;
import com.example.finalproject.repository.ProductRepository;
import com.example.finalproject.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final MemberRepository memberRepository;
    private final ProductRepository productRepository;

    // 1. 위시리스트 추가 (Toggle 방식: 있으면 삭제, 없으면 추가도 가능하지만 일단 추가만)
    @Transactional
    public void addWishlist(Long memberId, Long productId) {
        // 이미 찜했는지 확인
        if (wishlistRepository.findByMemberIdAndProductId(memberId, productId).isPresent()) {
            return; // 이미 있으면 무시 (또는 에러 처리)
        }

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("회원 없음"));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("상품 없음"));

        Wishlist wishlist = Wishlist.builder()
                .member(member)
                .product(product)
                .build();

        wishlistRepository.save(wishlist);
    }

    // 2. 위시리스트 조회
    @Transactional(readOnly = true)
    public List<WishlistDto> getMyWishlist(Long memberId) {
        return wishlistRepository.findByMemberIdOrderByCreatedAtDesc(memberId).stream()
                .map(WishlistDto::fromEntity)
                .collect(Collectors.toList());
    }

    // 3. 위시리스트 삭제
    @Transactional
    public void deleteWishlist(Long wishlistId) {
        wishlistRepository.deleteById(wishlistId);
    }
}