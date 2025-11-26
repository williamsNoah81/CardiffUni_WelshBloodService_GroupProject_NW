package com.example.demo.service.Controller;

import com.example.demo.service.model.Answer;
import com.example.demo.service.model.AnswerLog;
import com.example.demo.service.model.Question;
import com.example.demo.service.model.User;
import com.example.demo.service.Service.AnswerService;
import com.example.demo.service.Service.QuestionService;
import com.example.demo.service.Service.UserService;
import jakarta.servlet.http.HttpSession;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
public class TestController {

    private final UserService userService;
    private final QuestionService questionService;
    private final AnswerService answerService;

    /**
     * GET /api/test/current
     * Return current question + options + selected option id (if exists).
     */
    @GetMapping("/current")
    public ResponseEntity<?> getCurrentQuestion(HttpSession session) {
        try {
            User user = userService.getCurrentUser(session);
            boolean hasAnyAnswer = answerService.hasAnyAnswer(user);

            if (userService.hasFinishedTest(user, hasAnyAnswer)) {
                return ResponseEntity.ok(new CurrentQuestionResponse(true, null, null, null));
            }

            Question current = userService.getOrInitCurrentQuestion(user);
            List<Answer> options = questionService.getOptionsForQuestion(current);

            Optional<AnswerLog> existing =
                    answerService.getAnswerForQuestion(user, current);

            UUID selectedOptionId = existing.map(al -> al.getAnswer().getId()).orElse(null);

            QuestionDto qDto = new QuestionDto(current.getId(), current.getText());
            List<OptionDto> optDtos = options.stream()
                    .map(a -> new OptionDto(a.getId(), a.getText()))
                    .collect(Collectors.toList());

            CurrentQuestionResponse resp =
                    new CurrentQuestionResponse(false, qDto, optDtos, selectedOptionId);

            return ResponseEntity.ok(resp);

        } catch (IllegalStateException e) {
            return ResponseEntity.status(401).body("Please login first.");
        }
    }

    /**
     * POST /api/test/answer
     * Body: { "questionId": "UUID", "optionId": "UUID" }
     */
    @PostMapping("/answer")
    public ResponseEntity<?> submitAnswer(@RequestBody AnswerRequest req,
                                          HttpSession session) {
        try {
            User user = userService.getCurrentUser(session);

            Question question = questionService.getQuestionById(req.getQuestionId());
            Answer option = questionService.getAnswerById(req.getOptionId());

            answerService.saveOrUpdateAnswer(user, question, option);

            Question next = option.getNextQuestion();
            if (next == null) {
                userService.clearCurrentQuestion(user);
                return ResponseEntity.ok(new AnswerResponse(true));
            } else {
                userService.updateCurrentQuestion(user, next);
                return ResponseEntity.ok(new AnswerResponse(false));
            }

        } catch (IllegalStateException e) {
            return ResponseEntity.status(401).body("Please login first.");
        }
    }

    /**
     * GET /api/test/previous
     * Go to last answered question.
     */
    @GetMapping("/previous")
    public ResponseEntity<?> goToPreviousQuestion(HttpSession session) {
        try {
            User user = userService.getCurrentUser(session);

            Optional<AnswerLog> lastOpt = answerService.getLastAnswer(user);
            if (lastOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("No previous question.");
            }

            AnswerLog last = lastOpt.get();
            Question prevQuestion = last.getQuestion();
            List<Answer> options = questionService.getOptionsForQuestion(prevQuestion);

            userService.updateCurrentQuestion(user, prevQuestion);

            QuestionDto qDto = new QuestionDto(prevQuestion.getId(), prevQuestion.getText());
            List<OptionDto> optDtos = options.stream()
                    .map(a -> new OptionDto(a.getId(), a.getText()))
                    .collect(Collectors.toList());

            UUID selectedOptionId = last.getAnswer().getId();

            PreviousQuestionResponse resp =
                    new PreviousQuestionResponse(qDto, optDtos, selectedOptionId);

            return ResponseEntity.ok(resp);

        } catch (IllegalStateException e) {
            return ResponseEntity.status(401).body("Please login first.");
        }
    }

    // ===== DTO classes =====

    @Data
    @AllArgsConstructor
    public static class AnswerRequest {
        private UUID questionId;
        private UUID optionId;
    }

    @Data
    @AllArgsConstructor
    public static class QuestionDto {
        private UUID id;
        private String question_text; // front-end reads question_text
    }

    @Data
    @AllArgsConstructor
    public static class OptionDto {
        private UUID optionId;
        private String optionText;
    }

    @Data
    @AllArgsConstructor
    public static class CurrentQuestionResponse {
        private boolean completed;
        private QuestionDto question;
        private List<OptionDto> options;
        private UUID selectedOptionId;
    }

    @Data
    @AllArgsConstructor
    public static class PreviousQuestionResponse {
        private QuestionDto question;
        private List<OptionDto> options;
        private UUID selectedOptionId;
    }

    @Data
    @AllArgsConstructor
    public static class AnswerResponse {
        private boolean completed;
    }
}
