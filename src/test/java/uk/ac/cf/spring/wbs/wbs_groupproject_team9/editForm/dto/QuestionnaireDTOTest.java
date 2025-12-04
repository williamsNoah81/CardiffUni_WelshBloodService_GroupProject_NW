package uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class QuestionnaireDTOTest {

    private Validator validator;

    @BeforeEach
    public void setUp() {
        // Set up validator for the tests
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    // Pass, checks that valid data passes validation
    @Test
    public void ValidData() {
        // Create a valid questionnaire
        QuestionnaireDTO form = new QuestionnaireDTO();
        form.setName("Valid Title");
        form.setCategoryName("Test Category");
        form.setStartStatement("Test Starting Statement.");

        // Create a valid question wuth answers
        QuestionDTO question = new QuestionDTO();
        question.setQuestionText("Test first question?");
        question.setAnswers(List.of(new AnswerDTO(), new AnswerDTO()));
        form.setQuestions(List.of(question));

        // Run the validation
        Set<ConstraintViolation<QuestionnaireDTO>> errors = validator.validate(form);

        // Check there is no errors
        assertTrue(errors.isEmpty(), "Should have no validation errors for valid data");
    }

    // Checks that validation will fail when name is empty
    @Test
    public void WhenNameIsEmpty() {
        // Create quetionnaire with empty name
        QuestionnaireDTO form = new QuestionnaireDTO();
        form.setName("");
        form.setQuestions(new ArrayList<>());

        // Run validaiton
        Set<ConstraintViolation<QuestionnaireDTO>> errors = validator.validate(form);

        // Should fail
        assertFalse(errors.isEmpty(), "Should have validation errors");
        boolean hasTitleError = errors.stream()
                .anyMatch(v -> v.getMessage().equals("Questionnaire title is required"));
        assertTrue(hasTitleError, "Should return error message for empty title");
    }

    // Check that validation will fail when category name is empty
    @Test
    public void CategoryNameIsEmpty() {
        // Create questionnaire with empty category
        QuestionnaireDTO form = new QuestionnaireDTO();
        form.setName("Valid Title");
        form.setCategoryName("");
        form.setStartStatement("Valid Statement");

        // Add a question
        QuestionDTO q = new QuestionDTO();
        q.setQuestionText("Valid Q");
        q.setAnswers(List.of(new AnswerDTO(), new AnswerDTO()));
        form.setQuestions(List.of(q));

        // Run validation
        Set<ConstraintViolation<QuestionnaireDTO>> errors = validator.validate(form);

        // Should fail and show category error
        assertFalse(errors.isEmpty(), "Should have validation errors for empty category");
        boolean hasCategoryError = errors.stream()
                .anyMatch(v -> v.getMessage().equals("Category is required"));
        assertTrue(hasCategoryError, "Should return error message for empty category");
    }

    // Checks that validation will fail when start statement is too long
    @Test
    public void StartStatementIsTooLong() {
        // Create questionnaire with long start statement
        QuestionnaireDTO form = new QuestionnaireDTO();
        form.setName("Valid Title");
        String longText = "a".repeat(501);
        form.setStartStatement(longText);
        form.setQuestions(new ArrayList<>());

        // Run validation
        Set<ConstraintViolation<QuestionnaireDTO>> errors = validator.validate(form);

        // Should fail
        boolean hasSizeError = errors.stream()
                .anyMatch(v -> v.getMessage().contains("Start statement cannot be more than 500 characters"));
        assertTrue(hasSizeError, "Should return size error for long statement");
    }
}
