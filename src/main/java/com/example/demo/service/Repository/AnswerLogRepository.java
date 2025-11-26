package com.example.demo.service.Repository;

import com.example.demo.service.model.AnswerLog;
import com.example.demo.service.model.Question;
import com.example.demo.service.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AnswerLogRepository extends JpaRepository<AnswerLog, Long> {

    List<AnswerLog> findByUserOrderByAnsweredAtAsc(User user);

    Optional<AnswerLog> findTopByUserOrderByAnsweredAtDesc(User user);

    Optional<AnswerLog> findByUserAndQuestion(User user, Question question);
}
