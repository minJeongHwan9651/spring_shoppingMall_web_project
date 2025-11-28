package com.example.finalproject.repository;

import com.example.finalproject.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {

    // 내 장바구니 목록 조회
    List<Cart> findByMemberId(Long memberId);

    // 이미 장바구니에 있는 상품인지 확인 (수량 합치기 위함)
    Optional<Cart> findByMemberIdAndProductId(Long memberId, Long productId);

    // 장바구니 비우기 (주문 완료 후)
    void deleteByMemberId(Long memberId);
}
