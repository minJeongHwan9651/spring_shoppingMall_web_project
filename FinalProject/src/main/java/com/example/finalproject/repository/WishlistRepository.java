package com.example.finalproject.repository;

import com.example.finalproject.entity.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface WishlistRepository extends JpaRepository<Wishlist, Long> {
    // 내 위시리스트 목록 조회
    List<Wishlist> findByMemberIdOrderByCreatedAtDesc(Long memberId);

    // 이미 찜한 상품인지 확인
    Optional<Wishlist> findByMemberIdAndProductId(Long memberId, Long productId);
}