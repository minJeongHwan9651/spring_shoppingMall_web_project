package com.example.finalproject.controller;

import com.example.finalproject.dto.ProductDto;
import com.example.finalproject.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.ArrayList;
import java.util.List;

@Controller
public class ShopController {
    @Autowired
    private ProductService productService;

    @GetMapping("/shop")
    public String showShopList(Model model) {
        List<ProductDto> productDtos = productService.findAllProductsForShop();
        model.addAttribute("products", productDtos);
        return "shoppings/shop_grid";
    }

    @GetMapping("/shop/category/{category}")
    public String showShopListByCategory(@PathVariable Long category, Model model) {
        List<ProductDto> productDtos = productService.findProductsByCategory(category);
        model.addAttribute("products", productDtos);
        return "shoppings/shop_grid";
    }

    @GetMapping("/shop/{id}")
    public String showShopDetail(@PathVariable Long id, Model model) {
        ProductDto productDto = productService.findProductById(id);
        if (productDto == null) {
            return "redirect:/shop";
        }
        model.addAttribute("product", productDto);
        return "shoppings/product_details";
    }


}
