package uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.dto;

import lombok.Data;
import java.util.UUID;

// Stores a questions answer and related info so it can be used in the frontend
@Data
public class AnswerDTO {
    private UUID id;
    private String answerText;
    private UUID nextQuestionId;
    private String outcomeCode;
    private String nextQuestionRef;
}