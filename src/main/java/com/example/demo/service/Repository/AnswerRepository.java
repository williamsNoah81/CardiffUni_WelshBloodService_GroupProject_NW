package com.example.demo.service.Repository;

import com.example.demo.service.model.Answer;
import com.example.demo.service.model.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AnswerRepository extends JpaRepository<Answer, UUID> {

    List<Answer> findByQuestionOrderByIdAsc(Question question);
}
