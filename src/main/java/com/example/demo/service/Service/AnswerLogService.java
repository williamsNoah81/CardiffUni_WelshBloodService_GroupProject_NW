package com.example.demo.service.Service;

import com.example.demo.service.model.Answer;
import com.example.demo.service.model.AnswerLog;
import com.example.demo.service.model.Question;
import com.example.demo.service.model.User;
import com.example.demo.service.Repository.AnswerLogRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class AnswerLogService {

    private final AnswerLogRepository answerLogRepository;

    public AnswerLogService(AnswerLogRepository answerLogRepository) {
        this.answerLogRepository = answerLogRepository;
    }

    public void saveOrUpdateAnswer(User user, Question question, Answer answer) {
        Optional<AnswerLog> existingOpt =
                answerLogRepository.findByUserAndQuestion(user, question);

        AnswerLog log = existingOpt.orElseGet(AnswerLog::new);
        log.setUser(user);
        log.setQuestion(question);
        log.setAnswer(answer);
        log.setAnsweredAt(LocalDateTime.now());

        answerLogRepository.save(log);
    }

    public boolean hasAnyAnswer(User user) {
        List<AnswerLog> all = answerLogRepository.findByUserOrderByAnsweredAtAsc(user);
        return !all.isEmpty();
    }

    public Optional<AnswerLog> getAnswerForQuestion(User user, Question question) {
        return answerLogRepository.findByUserAndQuestion(user, question);
    }

    public Optional<AnswerLog> getLastAnswer(User user) {
        return answerLogRepository.findTopByUserOrderByAnsweredAtDesc(user);
    }
}
