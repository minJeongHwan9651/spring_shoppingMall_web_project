package com.example.finalproject.service;

import com.example.finalproject.dto.CartDetailDto;
import com.example.finalproject.entity.Cart;
import com.example.finalproject.entity.Member;
import com.example.finalproject.entity.Product;
import com.example.finalproject.repository.CartRepository;
import com.example.finalproject.repository.MemberRepository;
import com.example.finalproject.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final MemberRepository memberRepository;
    private final ProductRepository productRepository;

    // 1. 장바구니 담기
    public void addCart(Long memberId, Long productId, Long quantity) {
        // 이미 담겨있는지 확인
        Optional<Cart> existCart = cartRepository.findByMemberIdAndProductId(memberId, productId);

        if (existCart.isPresent()) {
            // 이미 있으면 수량만 증가 (Dirty Checking)
            Cart cart = existCart.get();
            cart.setQuantity(cart.getQuantity() + quantity);
        } else {
            // 없으면 새로 생성
            Member member = memberRepository.findById(memberId).orElseThrow();
            Product product = productRepository.findById(productId).orElseThrow();

            Cart cart = new Cart();
            cart.setMember(member);
            cart.setProduct(product);
            cart.setQuantity(quantity);
            cartRepository.save(cart);
        }
    }

    // 2. 장바구니 목록 조회
    @Transactional(readOnly = true)
    public List<CartDetailDto> getCartList(Long memberId) {
        List<Cart> cartList = cartRepository.findByMemberId(memberId);
        return cartList.stream()
                .map(CartDetailDto::fromEntity)
                .collect(Collectors.toList());
    }

    // 3. 장바구니 항목 삭제
    public void deleteCartItem(Long cartId) {
        cartRepository.deleteById(cartId);
    }
}
