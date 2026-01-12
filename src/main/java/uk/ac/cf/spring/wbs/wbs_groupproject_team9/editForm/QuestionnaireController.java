package uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm;

import jakarta.validation.Valid;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.dto.QuestionnaireDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

// Controller to handle requests for the questionnaire
@RestController
@RequestMapping("/api/questionnaire")
public class QuestionnaireController {

    // Start logger
    private static final Logger logger = LoggerFactory.getLogger(QuestionnaireController.class);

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
    public ResponseEntity<String> deleteQuestionnaire(@PathVariable String categoryName, Principal principal) {
        String username = (principal != null) ? principal.getName() : "Unknown";

        // Log of who is deleting the questionnaire
        logger.info("LOGGIN: User '{}' is attempting to delete questionnaire category '{}'", username, categoryName);

        try {
            questionnaireService.deleteQuestionnaireAndCategory(categoryName);

            // Log when user successfully deletes the questionnaire
            logger.info("LOGGIN: User '{}' successfully deleted the category:'{}'", username, categoryName);
            return ResponseEntity.ok("Deleted successfully");

        } catch (Exception e) {
            //logs is there is an error with deleting
            logger.error("User '{}' failed to delete the category: '{}'. Error: {}", username, categoryName, e.getMessage(), e);
            return ResponseEntity.badRequest().body("Error deleting: " + e.getMessage());
        }
    }

    // Endpoint to save changes made to questionnaire
    @PostMapping("/save")
    public ResponseEntity<String> saveQuestionnaire(@Valid @RequestBody QuestionnaireDTO questionnaireDTO, Principal principal) {
        String username = (principal != null) ? principal.getName() : "Unknown";

        // Log who is trying to make changes
        logger.info("LOGGIN: User '{}' is attempting to save questionnaire '{}'", username, questionnaireDTO.getName());

        try {
            questionnaireService.saveQuestionnaire(questionnaireDTO);

            //log of successfully saving a questionnaire
            logger.info("LOGGIN: User '{}' successfully saved questionnaire '{}'", username, questionnaireDTO.getName());
            return ResponseEntity.ok("Saved successfully");

        } catch (Exception e) {
            // Log errors
            logger.error("User '{}' failed to save questionnaire '{}'. Error: {}", username, questionnaireDTO.getName(), e.getMessage(), e);
            return ResponseEntity.badRequest().body("Error saving: " + e.getMessage());
        }
    }
}
