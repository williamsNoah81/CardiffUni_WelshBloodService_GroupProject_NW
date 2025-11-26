package uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.dto;

import lombok.Data;
import java.util.List;
import java.util.UUID;

@Data
public class QuestionnaireDTO {
    private UUID id;
    private String name;
    private String startStatement;
    private String categoryName;
    private List<QuestionDTO> questions;
}