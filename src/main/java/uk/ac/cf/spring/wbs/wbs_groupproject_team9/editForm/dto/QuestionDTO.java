package uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.util.List;
import java.util.UUID;

// Stores the question so it can be used in the frontend
@Data
public class QuestionDTO {
    private UUID id;

    @NotBlank(message = "Question name is required")
    @Size(max = 200, message = "The question must be less than 200 characters")
    private String questionText;

    @Size(max = 500, message = "Additional information must be more than 500 characters")
    private String questionInfo;

    @NotEmpty(message = "Each question must have at least two answers")
    @Size(min = 2, message = "You need at least 2 answers")
    private List<AnswerDTO> answers;
}