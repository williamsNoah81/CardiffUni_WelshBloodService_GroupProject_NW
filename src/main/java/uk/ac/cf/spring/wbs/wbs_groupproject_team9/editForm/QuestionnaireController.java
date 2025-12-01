package uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm;

import jakarta.validation.Valid;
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

    //  Endpoint to delete a quesitonnaire
    @DeleteMapping("/delete/{categoryName}")
    public ResponseEntity<String> deleteQuestionnaire(@PathVariable String categoryName) {
        try {
            questionnaireService.deleteQuestionnaireAndCategory(categoryName);
            return ResponseEntity.ok("Deleted successfully");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Error deleting: " + e.getMessage());
        }
    }

    // Endpoint to save changes made to questionnaire
    @PostMapping("/save")
    public ResponseEntity<String> saveQuestionnaire(@Valid @RequestBody QuestionnaireDTO questionnaireDTO) {
        try {
            questionnaireService.saveQuestionnaire(questionnaireDTO);
            return ResponseEntity.ok("Saved successfully");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Error saving: " + e.getMessage());
        }
    }
}