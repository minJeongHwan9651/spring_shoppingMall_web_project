package com.example.finalproject.service;

import com.example.finalproject.dto.ProductDto;
import com.example.finalproject.entity.Category;
import com.example.finalproject.entity.Product;
import com.example.finalproject.repository.CategoryRepository;
import com.example.finalproject.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ProductService {
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private CategoryRepository categoryRepository;

    public List<ProductDto> findAllProductsForShop() {
        return productRepository.findAll().stream()
                .map(product->ProductDto.EntityToDto(product)).collect(Collectors.toList());
    }

    public List<ProductDto> findProductsByCategory(Long category) {
        return productRepository.findByCategoryId(category).stream()
                .map(product -> ProductDto.EntityToDto(product)).collect(Collectors.toList());
    }

    public ProductDto findProductById(Long id) {
        return ProductDto.EntityToDto(productRepository.findById(id).orElse(null));
    }

    public List<ProductDto> getProductsByCategoryTop8(Long categoryId) {
        // 카테고리 이름으로 조회 (Repository에 메서드 필요: findByCategory_Name)
        return productRepository.findTop8ByCategoryIdOrderByCreatedAtDesc(categoryId).stream()
                .map(product->ProductDto.EntityToDto(product)).collect(Collectors.toList());
    }

    @Transactional
    public void updateProduct(Long id, ProductDto dto, MultipartFile file) throws IOException {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("상품 없음"));

        // 1. 텍스트 정보 수정
        product.setName(dto.getName());
        if (dto.getPrice() != null) product.setPrice(dto.getPrice());
        if (dto.getStock() != null) product.setStock(dto.getStock());
        product.setDescription(dto.getDescription());

        // [이미지 파일 처리]
        if (file != null && !file.isEmpty()) {
            // 1. 프로젝트 루트 경로 가져오기
            String projectPath = System.getProperty("user.dir");

            // 2. 저장할 폴더 지정 (프로젝트 폴더 바로 아래에 'uploads' 폴더 생성)
            // 주의: src 폴더 안이 아니라 프로젝트 최상위 루트에 만듭니다. (서버 재시작 없이 바로 보임!)
            String uploadDir = projectPath + "/uploads/";

            String originalName = file.getOriginalFilename();
            String uuid = UUID.randomUUID().toString();
            String saveName = uuid + "_" + originalName;

            File target = new File(uploadDir, saveName);

            // 폴더가 없으면 알아서 생성
            if (!target.getParentFile().exists()) {
                target.getParentFile().mkdirs();
            }

            file.transferTo(target);

            // [DB 저장] WebMvcConfig에서 /uploads/** 로 매핑했으므로 이렇게 저장
            product.setImageUrl("/uploads/" + saveName);
        }
    }

    @Transactional
    public void saveProduct(ProductDto dto, MultipartFile file) throws IOException {
        Product product = new Product(); // 새로 생성

        // 1. 정보 설정
        product.setName(dto.getName());
        product.setPrice(dto.getPrice());
        product.setStock(dto.getStock());
        product.setDescription(dto.getDescription());

        // 2. 이미지 파일 처리 (updateProduct와 동일한 로직)
        if (file != null && !file.isEmpty()) {
            String projectPath = System.getProperty("user.dir");
            String uploadDir = projectPath + "/uploads/";
            String saveName = UUID.randomUUID() + "_" + file.getOriginalFilename();

            File target = new File(uploadDir, saveName);
            if (!target.getParentFile().exists()) {
                target.getParentFile().mkdirs();
            }
            file.transferTo(target);

            if (dto.getCategoryId() != null) {
                Category category = categoryRepository.findById(dto.getCategoryId())
                        .orElseThrow(() -> new IllegalArgumentException("카테고리 없음"));
                product.setCategory(category);
            }

            product.setImageUrl("/uploads/" + saveName);
        }

        productRepository.save(product);
    }
}
