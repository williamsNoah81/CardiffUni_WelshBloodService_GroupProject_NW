package com.example.demo.service.Service;

import com.example.demo.service.model.Question;
import com.example.demo.service.model.User;
import com.example.demo.service.Repository.QuestionRepository;
import com.example.demo.service.Repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final QuestionRepository questionRepository;

    /**
     * Get current logged-in user from HttpSession.
     * Session should store "user_id" as a String of UUID.
     */
    public User getCurrentUser(HttpSession session) {
        String userIdStr = (String) session.getAttribute("user_id");
        if (userIdStr == null) {
            throw new IllegalStateException("User not logged in");
        }
        UUID userId = UUID.fromString(userIdStr);
        return userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found: " + userId));
    }

    /**
     * Get or initialize current question.
     * the "start question" should be set for different categories
     */
    public Question getOrInitCurrentQuestion(User user) {
        if (user.getCurrentQuestion() != null) {
            return user.getCurrentQuestion();
        }
        throw new IllegalStateException("current_question_id is not set for this user. " +
                "It should be set when user selects questionnaire/category.");
    }

    public void updateCurrentQuestion(User user, Question question) {
        user.setCurrentQuestion(question);
        userRepository.save(user);
    }

    public void clearCurrentQuestion(User user) {
        user.setCurrentQuestion(null);
        userRepository.save(user);
    }

    /**
     * If user has no currentQuestion but has answers, we treat it as finished.
     */
    public boolean hasFinishedTest(User user, boolean hasAnyAnswer) {
        return user.getCurrentQuestion() == null && hasAnyAnswer;
    }
}
