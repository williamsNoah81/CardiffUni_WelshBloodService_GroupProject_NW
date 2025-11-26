package uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

// Display edit form page in browser
@Controller
public class QuestionnairePageController {
    private final QuestionnaireService questionnaireService;

    public QuestionnairePageController(QuestionnaireService questionnaireService) {
        this.questionnaireService = questionnaireService;
    }

    @GetMapping("/edit-form")
    public String showEditForm(Model model) {
        model.addAttribute("categories", questionnaireService.getAllCategories());
        return "editForm/edit-form";
    }
}