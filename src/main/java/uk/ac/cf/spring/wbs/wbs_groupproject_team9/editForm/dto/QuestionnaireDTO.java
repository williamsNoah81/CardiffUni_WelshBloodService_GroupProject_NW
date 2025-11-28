package uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.util.List;
import java.util.UUID;

@Data
public class QuestionnaireDTO {
    private UUID id;

    private boolean newCategory;

    @NotBlank(message = "Category is required")
    @Size (min= 3 , max = 100, message = "Category must be between 3 and 100 characters")
    private String categoryName;

    @NotBlank(message = "Questionnaire title is required")
    @Size(min = 3, max = 100, message = " Title must be between 3 and 100 characters")
    private String name;

    @Size(max = 500, message = "Start statement cannot be more than 500 characters")
    private String startStatement;


    @NotEmpty(message = "A questionnaire must have at least one question")
    private List<QuestionDTO> questions;
}