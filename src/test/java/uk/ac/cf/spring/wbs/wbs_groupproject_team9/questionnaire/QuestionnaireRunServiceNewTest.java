package uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire;

import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.QuestionnaireRepository;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Answer;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Question;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Questionnaire;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.model.AnswerLog;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.model.Outcome;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.model.ReferenceResult;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.repository.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 *Cover the core business logic of the QuestionnaireRunService, including:
 *- Questionnaire navigation
 *- Backward navigation
 *- Submission of answers (with/without outcome)
 *- Construction of result view
 *- Creation/reuse of runs
 *- Search for unfinished runs
 */

class QuestionnaireRunServiceNewTest {

    private QuestionnaireRepository questionnaireRepository;
    private QuestionRepository questionRepository;
    private AnswerRepository answerRepository;
    private AnswerLogRepository answerLogRepository;
    private ReferenceResultRepository referenceResultRepository;
    private OutcomeRepository outcomeRepository;
    private CurrentHospitalService currentHospitalService;

    private QuestionnaireRunService service;

    @BeforeEach
    void setUp() {
        questionnaireRepository = mock(QuestionnaireRepository.class);
        questionRepository = mock(QuestionRepository.class);
        answerRepository = mock(AnswerRepository.class);
        answerLogRepository = mock(AnswerLogRepository.class);
        referenceResultRepository = mock(ReferenceResultRepository.class);
        outcomeRepository = mock(OutcomeRepository.class);
        currentHospitalService = mock(CurrentHospitalService.class);

        service = new QuestionnaireRunService(
                questionnaireRepository,
                questionRepository,
                answerRepository,
                answerLogRepository,
                referenceResultRepository,
                outcomeRepository,
                currentHospitalService
        );
    }



    /**
     * Without any AnswerLog, the first question and its options of this questionnaire should be returned.
     */
    @Test
    void loadCurrentQuestion_returnsFirstQuestion_whenNoLogs() {
        UUID questionnaireId = UUID.randomUUID();
        Questionnaire questionnaire = new Questionnaire();
        questionnaire.setId(questionnaireId);

        ReferenceResult ref = new ReferenceResult();
        ref.setQuestionnaire(questionnaire);
        ref.setOutcomeCode("PENDING");

        Question q1 = new Question();
        q1.setId(UUID.randomUUID());
        q1.setQuestionText("Q1");
        q1.setQuestionsOrder(1);

        when(answerLogRepository.findByReferenceResultOrderByTimestampAsc(ref))
                .thenReturn(List.of());
        when(questionRepository.findByQuestionnaire_IdOrderByQuestionsOrderAsc(questionnaireId))
                .thenReturn(List.of(q1));

        Answer opt1 = new Answer();
        opt1.setId(UUID.randomUUID());
        opt1.setAnswerText("Yes");
        when(answerRepository.findByQuestion_Id(q1.getId()))
                .thenReturn(List.of(opt1));

        QuestionnaireRunService.QuestionWithOptions result =
                service.loadCurrentQuestion(ref);

        assertNotNull(result);
        assertEquals(q1, result.question());
        assertEquals(1, result.options().size());
        assertNull(result.selectedOptionId());
        assertFalse(result.completed());
    }

    /**
     * Scene 2: There is already an AnswerLog and this answer has set the nextQuestionId.
     * The user should be redirected to the next question based on the value of nextQuestionId.
     */
    @Test
    void loadCurrentQuestion_usesNextQuestionId_whenLogsExist() {
        Questionnaire questionnaire = new Questionnaire();
        questionnaire.setId(UUID.randomUUID());

        ReferenceResult ref = new ReferenceResult();
        ref.setQuestionnaire(questionnaire);
        ref.setOutcomeCode("PENDING");

        Question q1 = new Question();
        q1.setId(UUID.randomUUID());
        q1.setQuestionText("Q1");

        Question q2 = new Question();
        UUID q2Id = UUID.randomUUID();
        q2.setId(q2Id);
        q2.setQuestionText("Q2");

        Answer answer1 = new Answer();
        answer1.setId(UUID.randomUUID());
        answer1.setQuestion(q1);
        answer1.setNextQuestionId(q2Id);

        AnswerLog log = new AnswerLog();
        log.setId(UUID.randomUUID());
        log.setQuestion(q1);
        log.setAnswer(answer1);
        log.setReferenceResult(ref);
        log.setTimestamp(LocalDateTime.now());

        when(answerLogRepository.findByReferenceResultOrderByTimestampAsc(ref))
                .thenReturn(List.of(log));
        when(questionRepository.findById(q2Id)).thenReturn(Optional.of(q2));

        Answer opt = new Answer();
        opt.setId(UUID.randomUUID());
        opt.setAnswerText("Option");
        when(answerRepository.findByQuestion_Id(q2Id)).thenReturn(List.of(opt));

        QuestionnaireRunService.QuestionWithOptions result =
                service.loadCurrentQuestion(ref);

        assertNotNull(result);
        assertEquals(q2, result.question());
        assertFalse(result.completed());
    }

    /**
     * Scene 3: There is already an AnswerLog, but the last answer does not have a nextQuestionId.
     * You should stay on the last question and pre-select this answer.
     */
    @Test
    void loadCurrentQuestion_lastAnswerWithoutNextId_staysOnSameQuestionAndPreselectsAnswer() {
        Questionnaire questionnaire = new Questionnaire();
        questionnaire.setId(UUID.randomUUID());

        ReferenceResult ref = new ReferenceResult();
        ref.setQuestionnaire(questionnaire);
        ref.setOutcomeCode("PENDING");

        Question q1 = new Question();
        UUID q1Id = UUID.randomUUID();
        q1.setId(q1Id);
        q1.setQuestionText("Last question");

        Answer answer1 = new Answer();
        UUID answerId = UUID.randomUUID();
        answer1.setId(answerId);
        answer1.setQuestion(q1);
        answer1.setNextQuestionId(null); // No next question.

        AnswerLog log = new AnswerLog();
        log.setId(UUID.randomUUID());
        log.setQuestion(q1);
        log.setAnswer(answer1);
        log.setReferenceResult(ref);
        log.setTimestamp(LocalDateTime.now());

        when(answerLogRepository.findByReferenceResultOrderByTimestampAsc(ref))
                .thenReturn(List.of(log));
        // Without nextQuestionId, the method questionRepository.findById will not be called.

        when(answerRepository.findByQuestion_Id(q1Id)).thenReturn(List.of(answer1));

        QuestionnaireRunService.QuestionWithOptions result =
                service.loadCurrentQuestion(ref);

        assertNotNull(result);
        assertEquals(q1, result.question());
        assertEquals(answerId, result.selectedOptionId());
        assertFalse(result.completed());
    }

    // =================== 回退逻辑 ===================

    /**
     * When clicking "Return to Previous Question", the last AnswerLog should be deleted.
     */
    @Test
    void goBackOneQuestion_deletesLastLog_ifExists() {
        ReferenceResult ref = new ReferenceResult();

        AnswerLog first = new AnswerLog();
        first.setId(UUID.randomUUID());

        AnswerLog last = new AnswerLog();
        last.setId(UUID.randomUUID());

        when(answerLogRepository.findByReferenceResultOrderByTimestampAsc(ref))
                .thenReturn(List.of(first, last));

        service.goBackOneQuestion(ref);

        verify(answerLogRepository).delete(last);
    }

    // =================== submitAnswer ===================

    /**
     * submitAnswer - The first time answering this question with no outcomeCode in the answer.
     * A new AnswerLog should be created, but the current run should not be terminated.
     */
    @Test
    void submitAnswer_createsNewLog_withoutOutcome_doesNotCompleteRun() {
        ReferenceResult ref = new ReferenceResult();
        ref.setOutcomeCode("PENDING");

        UUID questionId = UUID.randomUUID();
        UUID answerId = UUID.randomUUID();

        Question question = new Question();
        question.setId(questionId);

        Answer answer = new Answer();
        answer.setId(answerId);
        answer.setQuestion(question);
        answer.setOutcomeCode(null); // no outcome

        when(questionRepository.findById(questionId))
                .thenReturn(Optional.of(question));
        when(answerRepository.findById(answerId))
                .thenReturn(Optional.of(answer));
        when(answerLogRepository.findByReferenceResultAndQuestion(ref, question))
                .thenReturn(Optional.empty());

        String outcomeCode = service.submitAnswer(ref, questionId, answerId);

        assertNull(outcomeCode);
        assertEquals("PENDING", ref.getOutcomeCode());
        verify(answerLogRepository).save(any(AnswerLog.class));
        verify(referenceResultRepository, never()).save(ref);
    }

    /**
     * submitAnswer updates the existing AnswerLog (when a user changes their answer), and the process is still not complete.
     */
    @Test
    void submitAnswer_updatesExistingLog_whenAlreadyAnswered() {
        ReferenceResult ref = new ReferenceResult();
        ref.setOutcomeCode("PENDING");

        UUID questionId = UUID.randomUUID();
        UUID answerId = UUID.randomUUID();

        Question question = new Question();
        question.setId(questionId);

        Answer oldAnswer = new Answer();
        oldAnswer.setId(UUID.randomUUID());
        oldAnswer.setQuestion(question);

        Answer newAnswer = new Answer();
        newAnswer.setId(answerId);
        newAnswer.setQuestion(question);
        newAnswer.setOutcomeCode(null);

        AnswerLog existing = new AnswerLog();
        existing.setId(UUID.randomUUID());
        existing.setReferenceResult(ref);
        existing.setQuestion(question);
        existing.setAnswer(oldAnswer);

        when(questionRepository.findById(questionId))
                .thenReturn(Optional.of(question));
        when(answerRepository.findById(answerId))
                .thenReturn(Optional.of(newAnswer));
        when(answerLogRepository.findByReferenceResultAndQuestion(ref, question))
                .thenReturn(Optional.of(existing));

        String outcomeCode = service.submitAnswer(ref, questionId, answerId);

        assertNull(outcomeCode);
        assertEquals(newAnswer, existing.getAnswer());
        verify(answerLogRepository).save(existing);
        verify(referenceResultRepository, never()).save(ref);
    }

    /**
     * The answer of "submitAnswer" contains an "outcomeCode".
     * The ReferenceResult should be updated and the corresponding outcomeCode should be returned.
     */
    @Test
    void submitAnswer_withOutcome_updatesReferenceResult() {
        ReferenceResult ref = new ReferenceResult();
        ref.setOutcomeCode("PENDING");

        UUID questionId = UUID.randomUUID();
        UUID answerId = UUID.randomUUID();

        Question question = new Question();
        question.setId(questionId);

        Answer answer = new Answer();
        answer.setId(answerId);
        answer.setQuestion(question);
        answer.setOutcomeCode("END");

        when(questionRepository.findById(questionId))
                .thenReturn(Optional.of(question));
        when(answerRepository.findById(answerId))
                .thenReturn(Optional.of(answer));
        when(answerLogRepository.findByReferenceResultAndQuestion(ref, question))
                .thenReturn(Optional.empty());

        String outcomeCode = service.submitAnswer(ref, questionId, answerId);

        assertEquals("END", outcomeCode);
        assertEquals("END", ref.getOutcomeCode());
        verify(answerLogRepository).save(any(AnswerLog.class));
        verify(referenceResultRepository).save(ref);
    }



    /**
     * The "buildResultView" function will look up the "Outcome" based on the "outcomeCode".
     * And convert all the AnswerLog entries into a list of (question text, answer text) pairs.
     */
    @Test
    void buildResultView_populatesOutcomeAndAnswerRows() {
        ReferenceResult ref = new ReferenceResult();
        ref.setOutcomeCode("RCI");

        Outcome outcome = new Outcome();
        outcome.setCode("RCI");
        outcome.setLabel("Requires clinical interview");

        Question q = new Question();
        q.setQuestionText("Have you been ill recently?");

        Answer a = new Answer();
        a.setAnswerText("Yes");

        AnswerLog log = new AnswerLog();
        log.setQuestion(q);
        log.setAnswer(a);

        when(outcomeRepository.findById("RCI")).thenReturn(Optional.of(outcome));
        when(answerLogRepository.findByReferenceResultOrderByTimestampAsc(ref))
                .thenReturn(List.of(log));

        QuestionnaireRunService.ResultView view = service.buildResultView(ref);

        assertNotNull(view.outcome());
        assertEquals("RCI", view.outcome().getCode());
        assertEquals(1, view.answerRows().size());
        assertEquals("Have you been ill recently?", view.answerRows().get(0).questionText());
        assertEquals("Yes", view.answerRows().get(0).answerText());
    }


    /**
     * The "cancelRun" function should delete all the logs of this run and also delete the "ReferenceResult" itself.
     */
    @Test
    void cancelRun_deletesLogsAndReferenceResult() {
        ReferenceResult ref = new ReferenceResult();

        service.cancelRun(ref);

        verify(answerLogRepository).deleteByReferenceResult(ref);
        verify(referenceResultRepository).delete(ref);
    }

    /**
     * When a pending run already exists, getOrCreateRun should directly reuse it.
     */
    @Test
    void getOrCreateRun_reusesExistingPendingRun() {
        UUID questionnaireId = UUID.randomUUID();
        Questionnaire questionnaire = new Questionnaire();
        questionnaire.setId(questionnaireId);

        ReferenceResult existing = new ReferenceResult();
        existing.setId(UUID.randomUUID());
        existing.setQuestionnaire(questionnaire);

        when(questionnaireRepository.findById(questionnaireId))
                .thenReturn(Optional.of(questionnaire));
        when(currentHospitalService.getCurrentHospitalReferenceCode())
                .thenReturn("HOSP123");
        when(referenceResultRepository
                .findFirstByQuestionnaire_IdAndReferenceCodeAndOutcomeCodeAndIsEducational(
                        eq(questionnaireId),
                        eq("HOSP123"),
                        anyString(),
                        eq(true)))
                .thenReturn(Optional.of(existing));

        HttpSession session = mock(HttpSession.class);

        ReferenceResult result = service.getOrCreateRun(questionnaireId, "EDUCATIONAL", session);

        assertSame(existing, result);
        verify(referenceResultRepository, never()).save(any());
    }

    /**
     * When there is no pending run, getOrCreateRun should create a new ReferenceResult.
     * And set isEducational = false based on the mode=REFERRAL.
     */
    @Test
    void getOrCreateRun_createsNewPendingRunWhenNoneExists_referralMode() {
        UUID questionnaireId = UUID.randomUUID();
        Questionnaire questionnaire = new Questionnaire();
        questionnaire.setId(questionnaireId);

        when(questionnaireRepository.findById(questionnaireId))
                .thenReturn(Optional.of(questionnaire));
        when(currentHospitalService.getCurrentHospitalReferenceCode())
                .thenReturn("HOSP123");
        when(referenceResultRepository
                .findFirstByQuestionnaire_IdAndReferenceCodeAndOutcomeCodeAndIsEducational(
                        eq(questionnaireId),
                        eq("HOSP123"),
                        anyString(),
                        eq(false)))
                .thenReturn(Optional.empty());

        HttpSession session = mock(HttpSession.class);
        UUID userId = UUID.randomUUID();
        when(session.getAttribute("userId")).thenReturn(userId);

        when(referenceResultRepository.save(any(ReferenceResult.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ReferenceResult result = service.getOrCreateRun(questionnaireId, "REFERRAL", session);

        assertNotNull(result.getId());
        assertEquals(questionnaire, result.getQuestionnaire());
        assertEquals("HOSP123", result.getReferenceCode());
        assertEquals(Boolean.FALSE, result.getIsEducational());
        assertNotNull(result.getOutcomeCode());
        assertNotNull(result.getCreatedAt());

        verify(referenceResultRepository).save(result);
    }

    /**
     * isRunCompleted: When the outcomeCode is null or "PENDING", it should be regarded as not completed;
     * The other values are considered as completed.
     */
    @Test
    void isRunCompleted_behaviour() {
        ReferenceResult ref = new ReferenceResult();

        ref.setOutcomeCode(null);
        assertFalse(service.isRunCompleted(ref));

        ref.setOutcomeCode("PENDING");
        assertFalse(service.isRunCompleted(ref));

        ref.setOutcomeCode("END");
        assertTrue(service.isRunCompleted(ref));
    }

    /**
     * findFirstIncompleteRun: It should use the current hospital's reference_code and the PENDING outcome.
     * Search for unfinished runs from the repository.
     */
    @Test
    void findFirstIncompleteRun_delegatesToRepository() {
        ReferenceResult ref = new ReferenceResult();

        when(currentHospitalService.getCurrentHospitalReferenceCode())
                .thenReturn("HOSP123");
        when(referenceResultRepository.findFirstByReferenceCodeAndOutcomeCode(
                eq("HOSP123"),
                anyString()
        )).thenReturn(Optional.of(ref));

        Optional<ReferenceResult> result = service.findFirstIncompleteRun();

        assertTrue(result.isPresent());
        assertSame(ref, result.get());

        verify(currentHospitalService).getCurrentHospitalReferenceCode();
        verify(referenceResultRepository)
                .findFirstByReferenceCodeAndOutcomeCode(eq("HOSP123"), anyString());
    }
}
