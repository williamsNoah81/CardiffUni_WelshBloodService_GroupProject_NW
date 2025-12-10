package uk.ac.cf.spring.wbs.wbs_groupproject_team9.mainMenu;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.QuestionnaireRunService;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.model.ReferenceResult;

import java.util.Optional;

@Controller
@RequestMapping("/home")
public class HomeController {

    private final QuestionnaireRunService runService;

    public HomeController(QuestionnaireRunService runService) {
        this.runService = runService;
    }

    @GetMapping("/hospital")
    public String hospitalHomePage(Model model, HttpSession session) {

        // ---- 1. userRole ----
        Object userRoleObj = session.getAttribute("userRole");
        if (userRoleObj != null) {
            model.addAttribute("userRole", userRoleObj.toString());
            System.out.println(userRoleObj.toString());
        }

        // ---- 2. unfinished run ----
        model.addAttribute("hasUnfinishedRun", false);

        try {
            Optional<ReferenceResult> unfinishedOpt = runService.findFirstIncompleteRun();

            if (unfinishedOpt.isPresent()) {
                ReferenceResult ref = unfinishedOpt.get();
                model.addAttribute("hasUnfinishedRun", true);
                model.addAttribute("unfinishedQuestionnaireName", ref.getQuestionnaire().getName());
                model.addAttribute("unfinishedReferenceResultId", ref.getId());
            }
        } catch (IllegalStateException ex) {
            model.addAttribute("hasUnfinishedRun", false);
        }


        return "/main/hospitalHome";
    }

    @GetMapping("/lab")
    public String labHomePage() {
        return "/main/labHome";
    }

}
