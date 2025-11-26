package uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.util.UUID;

// Stores a questions answer and related info so it can be used in the frontend
@Data
public class AnswerDTO {
    private UUID id;

    @NotBlank(message = "Answer text is required")
    @Size(max = 100, message = "The answer text must be less than 100 characters")
    private String answerText;

    private UUID nextQuestionId;
    private String outcomeCode;

    private String nextQuestionRef;
}