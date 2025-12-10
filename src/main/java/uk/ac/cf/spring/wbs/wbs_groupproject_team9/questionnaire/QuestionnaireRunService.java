package uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire;

import jakarta.servlet.http.HttpSession;
import org.springframework.data.util.BeanLookup;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.QuestionnaireRepository;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Answer;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Question;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Questionnaire;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.login.entity.User;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.model.AnswerLog;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.model.Outcome;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.model.ReferenceResult;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.repository.AnswerLogRepository;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.repository.AnswerRepository;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.repository.OutcomeRepository;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.repository.QuestionRepository;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.repository.ReferenceResultRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class QuestionnaireRunService {

    // Special outcome code used to mark a run as "not yet completed"
    private static final String PENDING_OUTCOME_CODE = "PENDING";

    private final QuestionnaireRepository questionnaireRepository;
    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final AnswerLogRepository answerLogRepository;
    private final ReferenceResultRepository referenceResultRepository;
    private final OutcomeRepository outcomeRepository;
    private final CurrentHospitalService currentHospitalService;

    public QuestionnaireRunService(QuestionnaireRepository questionnaireRepository,
                                   QuestionRepository questionRepository,
                                   AnswerRepository answerRepository,
                                   AnswerLogRepository answerLogRepository,
                                   ReferenceResultRepository referenceResultRepository,
                                   OutcomeRepository outcomeRepository,
                                   CurrentHospitalService currentHospitalService) {
        this.questionnaireRepository = questionnaireRepository;
        this.questionRepository = questionRepository;
        this.answerRepository = answerRepository;
        this.answerLogRepository = answerLogRepository;
        this.referenceResultRepository = referenceResultRepository;
        this.outcomeRepository = outcomeRepository;
        this.currentHospitalService = currentHospitalService;
    }

    // Simple DTOs for controllers/templates
    public record QuestionWithOptions(Question question,
                                      List<Answer> options,
                                      UUID selectedOptionId,
                                      boolean completed) { }

    public record AnswerRow(String questionText, String answerText) { }

    public record ResultView(Outcome outcome, List<AnswerRow> answerRows) { }

    public Questionnaire loadQuestionnaire(UUID questionnaireId) {
        return questionnaireRepository.findById(questionnaireId)
                .orElseThrow(() -> new IllegalArgumentException("Questionnaire not found: " + questionnaireId));
    }

    /**
     * Get (or create) a pending run for:
     *   - the current hospital
     *   - the given questionnaire
     *
     * "Pending" is represented by outcome_code = 'PENDING' in reference_results.
     */
    private Boolean normalizeTestType(String mode){
        if(mode != null && mode.trim().equalsIgnoreCase("REFERRAL")){
            return false;
        }
        return true;
    }
    @Transactional
    public ReferenceResult getOrCreateRun(UUID questionnaireId, String mode, HttpSession session) {
        Questionnaire questionnaire = loadQuestionnaire(questionnaireId);
        Boolean isEducational = normalizeTestType(mode);
        // 1) Hospital identity from logged-in user (users.reference_code)
        String hospitalRefCode = currentHospitalService.getCurrentHospitalReferenceCode();

        // 2) Check if there is already a pending run for this hospital + questionnaire
        Optional<ReferenceResult> existing =
                referenceResultRepository
                        .findFirstByQuestionnaire_IdAndReferenceCodeAndOutcomeCodeAndIsEducational(
                                questionnaireId,
                                hospitalRefCode,
                                PENDING_OUTCOME_CODE,
                                isEducational
                        );

        if (existing.isPresent()) {
            return existing.get();
        }

        User user = (User) session.getAttribute("user");

        // 3) No pending run → create a new one
        ReferenceResult ref = new ReferenceResult();
        ref.setId(UUID.randomUUID());
        ref.setReferencer(UUID.fromString(session.getAttribute("userId").toString()));
        ref.setQuestionnaire(questionnaire);
        ref.setReferenceCode(hospitalRefCode);
        ref.setIsEducational(isEducational);
        ref.setOutcomeCode(PENDING_OUTCOME_CODE);  // 🔹 mark as pending
        ref.setCreatedAt(LocalDateTime.now());

        return referenceResultRepository.save(ref);
    }

    /**
     * A run is completed if outcome_code is not PENDING.
     */
    public boolean isRunCompleted(ReferenceResult ref) {
        String code = ref.getOutcomeCode();
        return code != null && !code.equals(PENDING_OUTCOME_CODE);
    }

    /**
     * Used by hospitalHome popup:
     * find one pending run (any questionnaire) for the current hospital.
     */
    public Optional<ReferenceResult> findFirstIncompleteRun() {
        String hospitalRefCode = currentHospitalService.getCurrentHospitalReferenceCode();
        return referenceResultRepository
                .findFirstByReferenceCodeAndOutcomeCode(hospitalRefCode, PENDING_OUTCOME_CODE);
    }

    /**
     * Decide which question to show for this run.
     * Uses answer logs + nextQuestionId; no current_question column needed.
     */
    public QuestionWithOptions loadCurrentQuestion(ReferenceResult ref) {
        List<AnswerLog> logs = answerLogRepository
                .findByReferenceResultOrderByTimestampAsc(ref);

        Question current;

        if (logs.isEmpty()) {
            // First time: take the first question ordered by questionsOrder
            List<Question> questions = questionRepository
                    .findByQuestionnaire_IdOrderByQuestionsOrderAsc(ref.getQuestionnaire().getId());
            if (questions.isEmpty()) {
                return null;
            }
            current = questions.get(0);
        } else {
            // Already answered: look at the last answer and its nextQuestionId
            AnswerLog last = logs.get(logs.size() - 1);
            Answer lastAnswer = last.getAnswer();
            UUID nextId = lastAnswer.getNextQuestionId();

            if (nextId == null) {
                // No next question configured → stay on the last question
                current = last.getQuestion();
            } else {
                current = questionRepository.findById(nextId)
                        .orElseThrow(() -> new IllegalStateException("Next question not found: " + nextId));
            }
        }

        List<Answer> options = answerRepository.findByQuestion_Id(current.getId());

        // If current question already has an answer, pre-select it
        UUID selectedOptId = logs.stream()
                .filter(l -> l.getQuestion().getId().equals(current.getId()))
                .reduce((a, b) -> b) // last answer wins
                .map(l -> l.getAnswer().getId())
                .orElse(null);

        boolean completed = isRunCompleted(ref);

        return new QuestionWithOptions(current, options, selectedOptId, completed);
    }

    /**
     * Remove the last answer log for this run (used when clicking "Back").
     */
    @Transactional
    public void goBackOneQuestion(ReferenceResult ref) {
        List<AnswerLog> logs = answerLogRepository
                .findByReferenceResultOrderByTimestampAsc(ref);
        if (!logs.isEmpty()) {
            AnswerLog last = logs.get(logs.size() - 1);
            answerLogRepository.delete(last);
        }
    }

    /**
     * Save selected answer for this question and run.
     * If the answer has an outcomeCode, mark the run finished
     * by overwriting the PENDING outcome.
     *
     * @return outcomeCode if finished, otherwise null.
     */
    @Transactional
    public String submitAnswer(ReferenceResult ref, UUID questionId, UUID answerId) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new IllegalArgumentException("Question not found: " + questionId));
        Answer answer = answerRepository.findById(answerId)
                .orElseThrow(() -> new IllegalArgumentException("Answer not found: " + answerId));

        Optional<AnswerLog> existing =
                answerLogRepository.findByReferenceResultAndQuestion(ref, question);

        AnswerLog log = existing.orElseGet(AnswerLog::new);
        if (log.getId() == null) {
            log.setReferenceResult(ref);
            log.setQuestion(question);
        }
        log.setAnswer(answer);
        log.setTimestamp(LocalDateTime.now());
        answerLogRepository.save(log);

        String outcomeCode = answer.getOutcomeCode();
        if (outcomeCode != null && !outcomeCode.isBlank()) {
            // Only now we set a real final outcome (END, RCI, etc.),
            // replacing the initial PENDING. This code MUST exist in outcomes(code).
            ref.setOutcomeCode(outcomeCode);
            referenceResultRepository.save(ref);
            return outcomeCode;
        }

        return null;
    }

    /**
     * Build data for the result page:
     * final outcome + (question, answer) pairs.
     */
    public ResultView buildResultView(ReferenceResult ref) {
        Outcome outcome = null;
        if (ref.getOutcomeCode() != null) {
            outcome = outcomeRepository.findById(ref.getOutcomeCode())
                    .orElse(null);
        }

        List<AnswerLog> logs = answerLogRepository
                .findByReferenceResultOrderByTimestampAsc(ref);

        List<AnswerRow> rows = logs.stream()
                .map(l -> new AnswerRow(
                        l.getQuestion().getQuestionText(),
                        l.getAnswer().getAnswerText()
                ))
                .toList();

        return new ResultView(outcome, rows);
    }

    /**
     * Cancel a run completely:
     * delete all answer logs and the ReferenceResult itself.
     */
    @Transactional
    public void cancelRun(ReferenceResult ref) {
        answerLogRepository.deleteByReferenceResult(ref);
        referenceResultRepository.delete(ref);
    }
}
