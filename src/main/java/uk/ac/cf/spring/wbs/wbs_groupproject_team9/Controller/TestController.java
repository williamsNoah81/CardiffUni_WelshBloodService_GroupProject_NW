package uk.ac.cf.spring.wbs.wbs_groupproject_team9.Controller;

import uk.ac.cf.spring.wbs.wbs_groupproject_team9.Service.AnswerLogService;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.Service.OutcomeService;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.Service.QuestionService;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.model.Answer;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.model.AnswerLog;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.model.Outcome;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.model.Question;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.model.Questionnaire;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/test")
public class TestController {

    private final QuestionService questionService;
    private final AnswerLogService answerLogService;
    private final OutcomeService outcomeService;

    public TestController(QuestionService questionService,
                          AnswerLogService answerLogService,
                          OutcomeService outcomeService) {
        this.questionService = questionService;
        this.answerLogService = answerLogService;
        this.outcomeService = outcomeService;
    }

    /**
     * Load current question for a given questionnaire + sessionKey.
     * If there are previous logs, continue from where the user left off.
     */
    @GetMapping("/current")
    public ResponseEntity<CurrentQuestionResponse> getCurrentQuestion(
            @RequestParam("questionnaireId") UUID questionnaireId,
            @RequestParam("sessionKey") String sessionKey) {

        Questionnaire qnr = questionService.getQuestionnaire(questionnaireId);

        List<AnswerLog> logs = answerLogService.getLogs(sessionKey, qnr);

        // If no logs yet, start from the first question
        if (logs.isEmpty()) {
            Question first = questionService.getFirstQuestionOfQuestionnaire(questionnaireId);
            QuestionDto qDto = QuestionDto.fromEntity(first);
            List<OptionDto> opts = first.getAnswers().stream()
                    .map(OptionDto::fromEntity)
                    .collect(Collectors.toList());

            CurrentQuestionResponse resp = CurrentQuestionResponse.notCompleted(qDto, opts, null);
            return ResponseEntity.ok(resp);
        }

        // There are previous logs
        AnswerLog lastLog = logs.get(logs.size() - 1);
        Answer chosen = lastLog.getAnswer();

        // If last chosen answer has next question -> continue
        if (chosen.getNextQuestion() != null) {
            Question next = chosen.getNextQuestion();
            QuestionDto qDto = QuestionDto.fromEntity(next);
            List<OptionDto> opts = next.getAnswers().stream()
                    .map(OptionDto::fromEntity)
                    .collect(Collectors.toList());
            CurrentQuestionResponse resp = CurrentQuestionResponse.notCompleted(qDto, opts, null);
            return ResponseEntity.ok(resp);
        }

        // If last chosen answer has an outcome -> questionnaire is already completed
        if (chosen.getOutcome() != null) {
            Outcome outcome = chosen.getOutcome();
            CurrentQuestionResponse resp = CurrentQuestionResponse.completed(outcome.getCode());
            return ResponseEntity.ok(resp);
        }

        // Fallback: stay on the last answered question and pre-select the chosen option
        Question lastQuestion = lastLog.getQuestion();
        QuestionDto qDto = QuestionDto.fromEntity(lastQuestion);
        List<OptionDto> opts = lastQuestion.getAnswers().stream()
                .map(OptionDto::fromEntity)
                .collect(Collectors.toList());
        CurrentQuestionResponse resp = CurrentQuestionResponse.notCompleted(
                qDto,
                opts,
                chosen.getId()
        );
        return ResponseEntity.ok(resp);
    }

    /**
     * Submit answer for the current question.
     * Decide next question or outcome.
     */
    @PostMapping("/answer")
    public ResponseEntity<AnswerResponse> submitAnswer(@RequestBody AnswerRequest req) {

        UUID questionnaireId = req.getQuestionnaireId();
        String sessionKey = req.getSessionKey();

        Questionnaire qnr = questionService.getQuestionnaire(questionnaireId);

        Question question = questionService.getQuestionById(req.getQuestionId());
        Answer chosenAnswer = questionService.getAnswerById(req.getAnswerId());

        // Save or update log
        answerLogService.saveOrUpdate(sessionKey, qnr, question, chosenAnswer);

        // If there is next question, send it
        if (chosenAnswer.getNextQuestion() != null) {
            Question next = chosenAnswer.getNextQuestion();
            QuestionDto qDto = QuestionDto.fromEntity(next);
            List<OptionDto> opts = next.getAnswers().stream()
                    .map(OptionDto::fromEntity)
                    .collect(Collectors.toList());

            AnswerResponse resp = AnswerResponse.notCompleted(qDto, opts);
            return ResponseEntity.ok(resp);
        }

        // If there is outcome, questionnaire completed
        if (chosenAnswer.getOutcome() != null) {
            Outcome outcome = chosenAnswer.getOutcome();
            AnswerResponse resp = AnswerResponse.completed(outcome.getCode());
            return ResponseEntity.ok(resp);
        }

        // No next question and no outcome: treat as finished without a specific outcome
        AnswerResponse resp = AnswerResponse.completed(null);
        return ResponseEntity.ok(resp);
    }

    /**
     * Go back to the previous question in the same questionnaire + sessionKey.
     */
    @GetMapping("/previous")
    public ResponseEntity<PreviousQuestionResponse> goToPreviousQuestion(
            @RequestParam("questionnaireId") UUID questionnaireId,
            @RequestParam("sessionKey") String sessionKey) {

        Questionnaire qnr = questionService.getQuestionnaire(questionnaireId);

        List<AnswerLog> logs = answerLogService.getLogs(sessionKey, qnr);

        if (logs.isEmpty()) {
            return ResponseEntity.ok(PreviousQuestionResponse.noPrevious());
        }

        AnswerLog targetLog;

        if (logs.size() == 1) {
            targetLog = logs.get(0);
        } else {
            AnswerLog last = logs.get(logs.size() - 1);
            answerLogService.delete(last);
            targetLog = logs.get(logs.size() - 2);
        }

        Question prevQuestion = targetLog.getQuestion();

        QuestionDto qDto = QuestionDto.fromEntity(prevQuestion);
        List<OptionDto> opts = prevQuestion.getAnswers().stream()
                .map(OptionDto::fromEntity)
                .collect(Collectors.toList());

        PreviousQuestionResponse resp =
                PreviousQuestionResponse.of(qDto, opts, targetLog.getAnswer().getId());

        return ResponseEntity.ok(resp);
    }

    // ===== DTOs =====

    public static class QuestionDto {
        private UUID id;
        private String text;
        private String imageUrl;

        public QuestionDto() {}

        public QuestionDto(UUID id, String text, String imageUrl) {
            this.id = id;
            this.text = text;
            this.imageUrl = imageUrl;
        }

        public static QuestionDto fromEntity(Question q) {
            return new QuestionDto(
                    q.getId(),
                    q.getQuestionText(),
                    q.getImagePath()
            );
        }

        public UUID getId() {
            return id;
        }

        public String getText() {
            return text;
        }

        public String getImageUrl() {
            return imageUrl;
        }
    }

    public static class OptionDto {
        private UUID id;
        private String text;

        public OptionDto() {}

        public OptionDto(UUID id, String text) {
            this.id = id;
            this.text = text;
        }

        public static OptionDto fromEntity(Answer a) {
            return new OptionDto(a.getId(), a.getAnswersText());
        }

        public UUID getId() {
            return id;
        }

        public String getText() {
            return text;
        }
    }

    public static class CurrentQuestionResponse {
        private boolean completed;
        private String outcomeCode;
        private QuestionDto question;
        private List<OptionDto> options;
        private UUID selectedOptionId;

        public CurrentQuestionResponse() {}

        public static CurrentQuestionResponse notCompleted(QuestionDto q,
                                                           List<OptionDto> opts,
                                                           UUID selectedOptionId) {
            CurrentQuestionResponse r = new CurrentQuestionResponse();
            r.completed = false;
            r.question = q;
            r.options = opts;
            r.selectedOptionId = selectedOptionId;
            return r;
        }

        public static CurrentQuestionResponse completed(String outcomeCode) {
            CurrentQuestionResponse r = new CurrentQuestionResponse();
            r.completed = true;
            r.outcomeCode = outcomeCode;
            return r;
        }

        public boolean isCompleted() {
            return completed;
        }

        public String getOutcomeCode() {
            return outcomeCode;
        }

        public QuestionDto getQuestion() {
            return question;
        }

        public List<OptionDto> getOptions() {
            return options;
        }

        public UUID getSelectedOptionId() {
            return selectedOptionId;
        }
    }

    public static class AnswerRequest {
        private UUID questionnaireId;
        private String sessionKey;
        private UUID questionId;
        private UUID answerId;

        public AnswerRequest() {}

        public UUID getQuestionnaireId() {
            return questionnaireId;
        }

        public String getSessionKey() {
            return sessionKey;
        }

        public UUID getQuestionId() {
            return questionId;
        }

        public UUID getAnswerId() {
            return answerId;
        }
    }

    public static class AnswerResponse {
        private boolean completed;
        private QuestionDto nextQuestion;
        private List<OptionDto> options;
        private String outcomeCode;

        public AnswerResponse() {}

        public static AnswerResponse notCompleted(QuestionDto q, List<OptionDto> opts) {
            AnswerResponse r = new AnswerResponse();
            r.completed = false;
            r.nextQuestion = q;
            r.options = opts;
            return r;
        }

        public static AnswerResponse completed(String outcomeCode) {
            AnswerResponse r = new AnswerResponse();
            r.completed = true;
            r.outcomeCode = outcomeCode;
            return r;
        }

        public boolean isCompleted() {
            return completed;
        }

        public QuestionDto getNextQuestion() {
            return nextQuestion;
        }

        public List<OptionDto> getOptions() {
            return options;
        }

        public String getOutcomeCode() {
            return outcomeCode;
        }
    }

    public static class PreviousQuestionResponse {
        private boolean hasPrevious;
        private QuestionDto question;
        private List<OptionDto> options;
        private UUID selectedOptionId;

        public PreviousQuestionResponse() {}

        public static PreviousQuestionResponse noPrevious() {
            PreviousQuestionResponse r = new PreviousQuestionResponse();
            r.hasPrevious = false;
            return r;
        }

        public static PreviousQuestionResponse of(QuestionDto q,
                                                  List<OptionDto> opts,
                                                  UUID selectedOptionId) {
            PreviousQuestionResponse r = new PreviousQuestionResponse();
            r.hasPrevious = true;
            r.question = q;
            r.options = opts;
            r.selectedOptionId = selectedOptionId;
            return r;
        }

        public boolean isHasPrevious() {
            return hasPrevious;
        }

        public QuestionDto getQuestion() {
            return question;
        }

        public List<OptionDto> getOptions() {
            return options;
        }

        public UUID getSelectedOptionId() {
            return selectedOptionId;
        }
    }
}
