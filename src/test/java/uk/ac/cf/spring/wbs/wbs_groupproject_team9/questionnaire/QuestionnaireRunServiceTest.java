package uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.QuestionnaireRepository;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Answer;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Question;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Questionnaire;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.model.AnswerLog;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.model.ReferenceResult;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.repository.AnswerLogRepository;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.repository.AnswerRepository;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.repository.OutcomeRepository;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.repository.QuestionRepository;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.repository.ReferenceResultRepository;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class QuestionnaireRunServiceTest {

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

    @Test
    void isRunCompleted_returnsFalseForNullOrPendingOutcome() {
        ReferenceResult ref1 = new ReferenceResult();
        ref1.setOutcomeCode(null);

        ReferenceResult ref2 = new ReferenceResult();
        ref2.setOutcomeCode("PENDING");

        ReferenceResult ref3 = new ReferenceResult();
        ref3.setOutcomeCode("END");

        assertFalse(service.isRunCompleted(ref1));
        assertFalse(service.isRunCompleted(ref2));
        assertTrue(service.isRunCompleted(ref3));
    }

    @Test
    void loadCurrentQuestion_firstTimeReturnsFirstQuestionWithOptions() {
        UUID questionnaireId = UUID.randomUUID();

        Questionnaire questionnaire = new Questionnaire();
        questionnaire.setId(questionnaireId);
        questionnaire.setName("ABO Check");

        ReferenceResult ref = new ReferenceResult();
        ref.setId(UUID.randomUUID());
        ref.setQuestionnaire(questionnaire);
        ref.setOutcomeCode("PENDING");

        // No logs yet for this run
        when(answerLogRepository.findByReferenceResultOrderByTimestampAsc(ref))
                .thenReturn(Collections.emptyList());

        // Two questions, ordered by questionsOrder
        Question q1 = new Question();
        q1.setId(UUID.randomUUID());
        q1.setQuestionsOrder(1);
        q1.setQuestionText("First question");

        Question q2 = new Question();
        q2.setId(UUID.randomUUID());
        q2.setQuestionsOrder(2);
        q2.setQuestionText("Second question");

        when(questionRepository
                .findByQuestionnaire_IdOrderByQuestionsOrderAsc(questionnaireId))
                .thenReturn(List.of(q1, q2));

        // Answers for first question
        Answer a1 = new Answer();
        a1.setId(UUID.randomUUID());
        a1.setAnswerText("Yes");
        a1.setQuestion(q1);

        Answer a2 = new Answer();
        a2.setId(UUID.randomUUID());
        a2.setAnswerText("No");
        a2.setQuestion(q1);

        when(answerRepository.findByQuestion_Id(q1.getId()))
                .thenReturn(List.of(a1, a2));

        QuestionnaireRunService.QuestionWithOptions result =
                service.loadCurrentQuestion(ref);

        assertNotNull(result);
        assertEquals(q1, result.question());
        assertEquals(List.of(a1, a2), result.options());
        assertNull(result.selectedOptionId());
        assertFalse(result.completed());

        verify(answerLogRepository).findByReferenceResultOrderByTimestampAsc(ref);
        verify(questionRepository)
                .findByQuestionnaire_IdOrderByQuestionsOrderAsc(questionnaireId);
        verify(answerRepository).findByQuestion_Id(q1.getId());
    }

    @Test
    void submitAnswer_withOutcomeUpdatesRunAndReturnsOutcomeCode() {
        UUID questionId = UUID.randomUUID();
        UUID answerId = UUID.randomUUID();

        Questionnaire questionnaire = new Questionnaire();
        questionnaire.setId(UUID.randomUUID());

        ReferenceResult ref = new ReferenceResult();
        ref.setId(UUID.randomUUID());
        ref.setQuestionnaire(questionnaire);
        ref.setOutcomeCode("PENDING");

        Question question = new Question();
        question.setId(questionId);

        Answer answer = new Answer();
        answer.setId(answerId);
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
}
