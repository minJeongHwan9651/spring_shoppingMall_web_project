package com.example.finalproject.controller;

import com.example.finalproject.dto.ProductDto;
import com.example.finalproject.service.CategoryService; // 리포지토리 대신 서비스 임포트
import com.example.finalproject.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/admin/products")
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductService productService;
    private final CategoryService categoryService; // [변경] Repository -> Service

    // 1. 상품 목록 페이지
    @GetMapping
    public String list(Model model) {
        // ProductService에서 DTO 리스트를 받아옴
        List<ProductDto> productList = productService.findAllProductsForShop();
        model.addAttribute("products", productList);
        return "admin/product-list";
    }

    // 2. 상품 등록 페이지 이동
    @GetMapping("/new")
    public String createForm(Model model) {
        // [변경] 서비스 통해서 카테고리 DTO 목록 가져오기
        model.addAttribute("categories", categoryService.getAllCategories());
        return "admin/product-form";
    }

    // 3. 상품 등록 처리 (POST)
    @PostMapping("/new")
    public String createProduct(ProductDto productDto,
                                @RequestParam("imageFile") MultipartFile imageFile) throws IOException {
        productService.saveProduct(productDto, imageFile);
        return "redirect:/admin/products";
    }

    // 4. 상품 수정 페이지 이동
    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            ProductDto productDto = productService.findProductById(id);

            if (productDto == null) {
                throw new IllegalArgumentException("상품 정보가 없습니다.");
            }

            model.addAttribute("product", productDto);
            // [변경] 서비스 통해서 카테고리 DTO 목록 가져오기
            model.addAttribute("categories", categoryService.getAllCategories());

            return "admin/product-edit";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "존재하지 않는 상품입니다.");
            return "redirect:/admin/products";
        }
    }

    // 5. 상품 수정 처리 (POST)
    @PostMapping("/edit/{id}")
    public String updateProduct(@PathVariable Long id,
                                ProductDto productDto,
                                @RequestParam(value = "imageFile", required = false) MultipartFile imageFile) throws IOException {

        productService.updateProduct(id, productDto, imageFile);
        return "redirect:/admin/products";
    }
}