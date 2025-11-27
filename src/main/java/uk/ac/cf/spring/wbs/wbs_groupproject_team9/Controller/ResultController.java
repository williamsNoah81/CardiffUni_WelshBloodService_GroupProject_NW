package uk.ac.cf.spring.wbs.wbs_groupproject_team9.Controller;

import uk.ac.cf.spring.wbs.wbs_groupproject_team9.Service.AnswerLogService;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.Service.OutcomeService;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.Service.QuestionService;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.model.AnswerLog;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.model.Outcome;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.model.Questionnaire;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/result")
public class ResultController {

    private final QuestionService questionService;
    private final AnswerLogService answerLogService;
    private final OutcomeService outcomeService;

    public ResultController(QuestionService questionService,
                            AnswerLogService answerLogService,
                            OutcomeService outcomeService) {
        this.questionService = questionService;
        this.answerLogService = answerLogService;
        this.outcomeService = outcomeService;
    }

    /**
     * Load result summary for a given questionnaire + sessionKey.
     */
    @GetMapping
    public ResponseEntity<ResultDto> getResult(
            @RequestParam("questionnaireId") UUID questionnaireId,
            @RequestParam("sessionKey") String sessionKey) {

        Questionnaire qnr = questionService.getQuestionnaire(questionnaireId);

        List<AnswerLog> logs = answerLogService.getLogs(sessionKey, qnr);

        String outcomeCode = null;
        Outcome outcome = null;

        if (!logs.isEmpty()) {
            AnswerLog last = logs.get(logs.size() - 1);
            if (last.getAnswer().getOutcome() != null) {
                outcome = last.getAnswer().getOutcome();
                outcomeCode = outcome.getCode();
            }
        }

        ResultDto dto = new ResultDto();
        dto.setOutcomeCode(outcomeCode);
        if (outcome != null) {
            dto.setOutcomeLabel(outcome.getLabel());
            dto.setOutcomeDescription(outcome.getDescriptions());
        }

        dto.setAnswers(
                logs.stream()
                        .map(log -> new AnswerItemDto(
                                log.getQuestion().getQuestionText(),
                                log.getAnswer().getAnswersText()
                        ))
                        .collect(Collectors.toList())
        );

        return ResponseEntity.ok(dto);
    }

    public static class ResultDto {
        private String outcomeCode;
        private String outcomeLabel;
        private String outcomeDescription;
        private List<AnswerItemDto> answers;

        public String getOutcomeCode() {
            return outcomeCode;
        }

        public void setOutcomeCode(String outcomeCode) {
            this.outcomeCode = outcomeCode;
        }

        public String getOutcomeLabel() {
            return outcomeLabel;
        }

        public void setOutcomeLabel(String outcomeLabel) {
            this.outcomeLabel = outcomeLabel;
        }

        public String getOutcomeDescription() {
            return outcomeDescription;
        }

        public void setOutcomeDescription(String outcomeDescription) {
            this.outcomeDescription = outcomeDescription;
        }

        public List<AnswerItemDto> getAnswers() {
            return answers;
        }

        public void setAnswers(List<AnswerItemDto> answers) {
            this.answers = answers;
        }
    }

    public static class AnswerItemDto {
        private String question;
        private String answer;

        public AnswerItemDto() {}

        public AnswerItemDto(String question, String answer) {
            this.question = question;
            this.answer = answer;
        }

        public String getQuestion() {
            return question;
        }

        public String getAnswer() {
            return answer;
        }
    }
}
