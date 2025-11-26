package uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.dto;

import lombok.Data;
import java.util.List;
import java.util.UUID;

// Stores the question so it can be used in the frontend
@Data
public class QuestionDTO {
    private UUID id;
    private String questionText;
    private String questionInfo;
    private List<AnswerDTO> answers;
}