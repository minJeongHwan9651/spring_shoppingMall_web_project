package com.example.finalproject.controller;

import com.example.finalproject.dto.ProductDto;
import com.example.finalproject.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Controller
public class PageController {
    @Autowired
    ProductService productService;

    @GetMapping("/about-us")
    public String aboutUs() {
        return "about-us";
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("shirtsProducts", productService.getProductsByCategoryTop8(1L));
        model.addAttribute("jacketsProducts", productService.getProductsByCategoryTop8(2L));
        model.addAttribute("jeansProducts", productService.getProductsByCategoryTop8(3L));
        model.addAttribute("dressesProducts", productService.getProductsByCategoryTop8(4L));
        model.addAttribute("sneakersProducts", productService.getProductsByCategoryTop8(5L));
        return "main-page";
    }
}
