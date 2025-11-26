package uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm;

import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.dto.QuestionnaireDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// Controller to handle requests for the questionnaire
@RestController
@RequestMapping("/api/questionnaire")
public class QuestionnaireController {

    private final QuestionnaireService questionnaireService;
    public QuestionnaireController(QuestionnaireService questionnaireService) {
        this.questionnaireService = questionnaireService;
    }

    // Get a questionnaire by category name
    @GetMapping("/{categoryName}")
    public ResponseEntity<QuestionnaireDTO> getQuestionnaire(@PathVariable String categoryName) {
        QuestionnaireDTO data = questionnaireService.getQuestionnaireByCategory(categoryName);
        if (data != null) {
            return ResponseEntity.ok(data);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}