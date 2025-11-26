package com.example.demo.service.Service;

import com.example.demo.service.model.Answer;
import com.example.demo.service.model.Question;
import com.example.demo.service.Repository.AnswerRepository;
import com.example.demo.service.Repository.QuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;

    public Question getQuestionById(UUID id) {
        return questionRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Question not found: " + id));
    }

    public List<Answer> getOptionsForQuestion(Question question) {
        return answerRepository.findByQuestionOrderByIdAsc(question);
    }

    public Answer getAnswerById(UUID optionId) {
        return answerRepository.findById(optionId)
                .orElseThrow(() -> new NoSuchElementException("Answer option not found: " + optionId));
    }
}
