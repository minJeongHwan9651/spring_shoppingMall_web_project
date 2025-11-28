package com.example.finalproject.controller;

import com.example.finalproject.dto.AnswerDto;
import com.example.finalproject.dto.QnaResponseDto;
import com.example.finalproject.service.QnaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin/qna")
@RequiredArgsConstructor
public class AdminQnaController {

    private final QnaService qnaService;

    // 1. 관리자용 문의 목록 조회
    @GetMapping("/list")
    public String list(Model model) {
        List<QnaResponseDto> qnaList = qnaService.getAllQnaList();
        model.addAttribute("qnaList", qnaList);
        return "admin/qna-list"; // 목록 페이지
    }

    // 2. 문의 상세 및 답변 작성 페이지
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        QnaResponseDto qna = qnaService.getQnaDetail(id);
        model.addAttribute("qna", qna);
        return "admin/qna-detail"; // 상세 페이지
    }

    // 3. 답변 등록 처리 (POST)
    @PostMapping("/answer")
    public String registerAnswer(@ModelAttribute AnswerDto answerDto) {
        qnaService.registerAnswer(answerDto.getQnaId(), answerDto.getContent());
        return "redirect:/admin/qna/list"; // 답변 후 목록으로 이동
    }
}