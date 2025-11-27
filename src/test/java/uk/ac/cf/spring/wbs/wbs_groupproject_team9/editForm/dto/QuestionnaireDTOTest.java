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
        // Build validator used for testing
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    public void shouldPassValidationWithValidData() {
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
    public void shouldFailWhenNameIsEmpty() {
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

    // Checks that validation will fail when start statement is too long
    @Test
    public void shouldFailWhenStartStatementIsTooLong() {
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
