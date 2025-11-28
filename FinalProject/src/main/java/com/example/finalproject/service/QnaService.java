package com.example.finalproject.service;

import com.example.finalproject.dto.QnaDto;
import com.example.finalproject.dto.QnaResponseDto;
import com.example.finalproject.entity.Answer;
import com.example.finalproject.entity.Qna;
import com.example.finalproject.repository.AnswerRepository;
import com.example.finalproject.repository.QnaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // import 주의

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QnaService {

    private final QnaRepository qnaRepository;
    private final AnswerRepository answerRepository;

    // QnA 저장
    @Transactional
    public void saveQna(QnaDto qnaDto) {
        // DTO에 만들어둔 toEntity() 사용
        Qna qna = qnaDto.toEntity();
        qnaRepository.save(qna);
    }

    @Transactional(readOnly = true)
    public List<QnaResponseDto> getAllQnaList() {
        List<Qna> qnaList = qnaRepository.findAllByOrderByCreatedAtDesc();

        // Stream을 사용해 List<Qna> -> List<QnaResponseDto> 변환
        return qnaList.stream()
                .map(QnaResponseDto::new) // QnaResponseDto 생성자 호출
                .collect(Collectors.toList());
    }

    // 3. QnA 상세 조회 (답변 확인용) - [새로 추가된 메서드]
    @Transactional(readOnly = true)
    public QnaResponseDto getQnaDetail(Long id) {
        Qna qna = qnaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("해당 문의가 없습니다. id=" + id));

        return new QnaResponseDto(qna);
    }

    @Transactional
    public void registerAnswer(Long qnaId, String content) {
        // 1. 질문 찾기
        Qna qna = qnaRepository.findById(qnaId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 문의입니다."));

        // 2. 이미 답변이 있는지 확인 (수정 로직을 원하면 이 부분을 변경)
        if (qna.getAnswer() != null) {
            throw new IllegalStateException("이미 답변이 등록된 문의입니다.");
        }

        // 3. 답변 엔티티 생성
        Answer answer = new Answer();
        answer.setContent(content);
        answer.setQna(qna); // 연관관계 설정 (Answer -> Qna)

        // 4. 저장
        answerRepository.save(answer);
    }
}