package uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.support.SessionStatus;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.QuestionnaireRepository;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Questionnaire;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.model.ReferenceResult;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.repository.ReferenceResultRepository;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.repository.AnswerLogRepository;

import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/questionnaire")
public class QuestionnaireRunController {

    private final QuestionnaireRunService runService;
    private final QuestionnaireRepository questionnaireRepository;
    private final ReferenceResultRepository referenceResultRepository;
    private final AnswerLogRepository answerLogRepository;
    public QuestionnaireRunController(QuestionnaireRunService runService,
                                      QuestionnaireRepository questionnaireRepository,
                                      ReferenceResultRepository referenceResultRepository,AnswerLogRepository answerLogRepository) {
        this.runService = runService;
        this.questionnaireRepository = questionnaireRepository;
        this.referenceResultRepository = referenceResultRepository;
        this.answerLogRepository = answerLogRepository;
    }

    @GetMapping("/categories")
    public String showCategories(
            @RequestParam(name = "mode", required = false) String mode,
            Model model

    ) {
        if (mode == null || mode.isBlank()) {
            mode = "EDUCATIONAL";
        }

        List<Questionnaire> questionnaires = questionnaireRepository.findAllWithQuestions();
        model.addAttribute("questionnaires", questionnaires);
        model.addAttribute("mode", mode);

        return "questionnaire/categories";
    }

    @GetMapping("/start")
    public String startQuestionnaire(
            @RequestParam("questionnaireId") UUID questionnaireId,
            @RequestParam(name = "mode", required = false) String mode,
            SessionStatus sessionStatus, HttpSession session) {
        if (mode == null || mode.isBlank()) {
            mode = "EDUCATIONAL";
        }
        ReferenceResult ref = runService.getOrCreateRun(questionnaireId, mode, session );
        return "redirect:/questionnaire/test?referenceResultId=" + ref.getId();
    }

    @GetMapping("/test")
    public String showQuestion(@RequestParam("referenceResultId") UUID refId,
                               Model model) {

        ReferenceResult ref = referenceResultRepository.findById(refId)
                .orElseThrow(() -> new IllegalArgumentException("Run not found: " + refId));

        QuestionnaireRunService.QuestionWithOptions qwo = runService.loadCurrentQuestion(ref);

        if (qwo == null) {
            model.addAttribute("referenceResultId", ref.getId());
            model.addAttribute("questionnaireName", ref.getQuestionnaire().getName());
            model.addAttribute("startStatement", ref.getQuestionnaire().getStartStatement());
            model.addAttribute("errorMessage",
                    "This questionnaire has no questions configured. Please contact the system administrator.");
            return "questionnaire/test";
        }

        Questionnaire qn = ref.getQuestionnaire();

        model.addAttribute("referenceResultId", ref.getId());
        model.addAttribute("questionnaireName", qn.getName());
        model.addAttribute("startStatement", qn.getStartStatement());

        model.addAttribute("question", qwo.question());
        model.addAttribute("options", qwo.options());
        model.addAttribute("selectedOptionId", qwo.selectedOptionId());
        model.addAttribute("completed", qwo.completed());

        return "questionnaire/test";
    }

    @PostMapping("/answer")
    public String handleAnswer(@RequestParam("referenceResultId") UUID refId,
                               @RequestParam("questionId") UUID questionId,
                               @RequestParam(value = "answerId", required = false) UUID answerId,
                               @RequestParam("action") String action) {

        ReferenceResult ref = referenceResultRepository.findById(refId)
                .orElseThrow(() -> new IllegalArgumentException("Run not found: " + refId));

        if ("back".equals(action)) {
            runService.goBackOneQuestion(ref);
            return "redirect:/questionnaire/test?referenceResultId=" + ref.getId();
        }

        if (answerId == null) {
            return "redirect:/questionnaire/test?referenceResultId=" + ref.getId();
        }

        String outcomeCode = runService.submitAnswer(ref, questionId, answerId);

        if (outcomeCode != null && !outcomeCode.isBlank()) {
            return "redirect:/questionnaire/result?referenceResultId=" + ref.getId();
        }

        return "redirect:/questionnaire/test?referenceResultId=" + ref.getId();
    }

    @GetMapping("/result")
    public String showResult(@RequestParam("referenceResultId") UUID refId,
                             Model model) {

        ReferenceResult ref = referenceResultRepository.findById(refId)
                .orElseThrow(() -> new IllegalArgumentException("Run not found: " + refId));

        QuestionnaireRunService.ResultView view = runService.buildResultView(ref);

        model.addAttribute("outcome", view.outcome());
        model.addAttribute("answerLogs", view.answerRows());
        model.addAttribute("homeUrl", "/home/hospital");

        return "questionnaire/result";
    }
    @PostMapping("/admin/{id}/reset-logs")
    public String resetLogs(@PathVariable UUID id) {
        answerLogRepository.deleteByAnswer_Question_Questionnaire_Id(id);
        return "redirect:/edit/questionnaire/" + id;
    }
    @PostMapping("/cancel")
    public String cancelRun(@RequestParam("referenceResultId") UUID refId) {
        ReferenceResult ref = referenceResultRepository.findById(refId)
                .orElseThrow(() -> new IllegalArgumentException("Run not found: " + refId));
        runService.cancelRun(ref);
        return "redirect:/home/hospital";
    }
}