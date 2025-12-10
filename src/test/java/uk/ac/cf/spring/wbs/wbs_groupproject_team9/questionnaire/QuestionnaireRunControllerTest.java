package uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.QuestionnaireRepository;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Questionnaire;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Question;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Answer;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.model.ReferenceResult;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.model.Outcome;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.repository.ReferenceResultRepository;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.repository.AnswerLogRepository;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(QuestionnaireRunController.class)
@AutoConfigureMockMvc(addFilters = false) 
class QuestionnaireRunControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private QuestionnaireRunService runService;

    @MockBean
    private QuestionnaireRepository questionnaireRepository;

    @MockBean
    private ReferenceResultRepository referenceResultRepository;

    @MockBean
    private AnswerLogRepository answerLogRepository;

    @WithMockUser(username="testuser", password="test123", roles="HOSPITAL_USER")
    @Test
    void showCategories_usesDefaultModeAndReturnsView() throws Exception {
        Questionnaire q = new Questionnaire();
        q.setId(UUID.randomUUID());
        q.setName("ABO Check");

        when(questionnaireRepository.findAllWithQuestions()).thenReturn(List.of(q));

        mockMvc.perform(get("/questionnaire/categories"))
                .andExpect(status().isOk())
                .andExpect(view().name("questionnaire/categories"))
                .andExpect(model().attributeExists("questionnaires"))
                .andExpect(model().attribute("mode", "EDUCATIONAL"));

        verify(questionnaireRepository).findAllWithQuestions();
    }

//    @Test
//    void startQuestionnaire_redirectsToTestWithReferenceResultId() throws Exception {
//        UUID questionnaireId = UUID.randomUUID();
//        UUID refId = UUID.randomUUID();
//
//        ReferenceResult ref = new ReferenceResult();
//        ref.setId(refId);
//
//        // QuestionnaireRunService.getOrCreateRun(UUID questionnaireId, String testType)
//        when(runService.getOrCreateRun(questionnaireId, "EDUCATIONAL")).thenReturn(ref);
//
//        mockMvc.perform(get("/questionnaire/start")
//                        .param("questionnaireId", questionnaireId.toString()))
//                .andExpect(status().is3xxRedirection())
//                .andExpect(redirectedUrl("/questionnaire/test?referenceResultId=" + refId));
//
//        verify(runService).getOrCreateRun(questionnaireId, "EDUCATIONAL");
//    }

    @WithMockUser(username="testuser", password="test123", roles="HOSPITAL_USER")
    @Test
    void showQuestion_whenNoQuestionsConfigured_showsErrorMessage() throws Exception {
        UUID refId = UUID.randomUUID();

        Questionnaire questionnaire = new Questionnaire();
        questionnaire.setId(UUID.randomUUID());
        questionnaire.setName("ABO Check");
        questionnaire.setStartStatement("Start here");

        ReferenceResult ref = new ReferenceResult();
        ref.setId(refId);
        ref.setQuestionnaire(questionnaire);

        when(referenceResultRepository.findById(refId)).thenReturn(java.util.Optional.of(ref));

        when(runService.loadCurrentQuestion(ref)).thenReturn(null);

        mockMvc.perform(get("/questionnaire/test")
                        .param("referenceResultId", refId.toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("questionnaire/test"))
                .andExpect(model().attribute("referenceResultId", refId))
                .andExpect(model().attribute("questionnaireName", "ABO Check"))
                .andExpect(model().attribute("startStatement", "Start here"))
                .andExpect(model().attributeExists("errorMessage"));

        verify(referenceResultRepository).findById(refId);
        verify(runService).loadCurrentQuestion(ref);
    }

    @WithMockUser(username="testuser", password="test123", roles="HOSPITAL_USER")
    @Test
    void showQuestion_withQuestion_populatesModel() throws Exception {
        UUID refId = UUID.randomUUID();

        Questionnaire questionnaire = new Questionnaire();
        questionnaire.setId(UUID.randomUUID());
        questionnaire.setName("ABO Check");
        questionnaire.setStartStatement("Start here");

        ReferenceResult ref = new ReferenceResult();
        ref.setId(refId);
        ref.setQuestionnaire(questionnaire);

        Question question = new Question();
        question.setId(UUID.randomUUID());
        question.setQuestionText("First question");

        Answer answer = new Answer();
        answer.setId(UUID.randomUUID());
        answer.setAnswerText("Yes");

        UUID selectedOptionId = answer.getId();


        // record QuestionWithOptions(Question question, List<Answer> options, UUID selectedOptionId, boolean completed)
        QuestionnaireRunService.QuestionWithOptions qwo =
                new QuestionnaireRunService.QuestionWithOptions(
                        question,
                        List.of(answer),
                        selectedOptionId,
                        false
                );

        when(referenceResultRepository.findById(refId)).thenReturn(java.util.Optional.of(ref));
        when(runService.loadCurrentQuestion(ref)).thenReturn(qwo);

        mockMvc.perform(get("/questionnaire/test")
                        .param("referenceResultId", refId.toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("questionnaire/test"))
                .andExpect(model().attribute("referenceResultId", refId))
                .andExpect(model().attribute("questionnaireName", "ABO Check"))
                .andExpect(model().attribute("startStatement", "Start here"))
                .andExpect(model().attribute("question", question))
                .andExpect(model().attribute("options", List.of(answer)))
                .andExpect(model().attribute("selectedOptionId", selectedOptionId))
                .andExpect(model().attribute("completed", false));

        verify(referenceResultRepository).findById(refId);
        verify(runService).loadCurrentQuestion(ref);
    }

    @Test
    void handleAnswer_whenBackAction_goesBackOneQuestion() throws Exception {
        UUID refId = UUID.randomUUID();
        UUID questionId = UUID.randomUUID();

        ReferenceResult ref = new ReferenceResult();
        ref.setId(refId);

        when(referenceResultRepository.findById(refId)).thenReturn(java.util.Optional.of(ref));

        mockMvc.perform(post("/questionnaire/answer")
                        .param("referenceResultId", refId.toString())
                        .param("questionId", questionId.toString())
                        .param("action", "back"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/questionnaire/test?referenceResultId=" + refId));

        verify(referenceResultRepository).findById(refId);
        verify(runService).goBackOneQuestion(ref);
    }

    @Test
    void handleAnswer_withOutcome_redirectsToResult() throws Exception {
        UUID refId = UUID.randomUUID();
        UUID questionId = UUID.randomUUID();
        UUID answerId = UUID.randomUUID();

        ReferenceResult ref = new ReferenceResult();
        ref.setId(refId);

        when(referenceResultRepository.findById(refId)).thenReturn(java.util.Optional.of(ref));

        when(runService.submitAnswer(ref, questionId, answerId)).thenReturn("END");

        mockMvc.perform(post("/questionnaire/answer")
                        .param("referenceResultId", refId.toString())
                        .param("questionId", questionId.toString())
                        .param("answerId", answerId.toString())
                        .param("action", "submit"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/questionnaire/result?referenceResultId=" + refId));

        verify(referenceResultRepository).findById(refId);
        verify(runService).submitAnswer(ref, questionId, answerId);
    }

    @WithMockUser(username="testuser", password="test123", roles="HOSPITAL_USER")
    @Test
    void showResult_buildsResultViewAndReturnsResultTemplate() throws Exception {
        UUID refId = UUID.randomUUID();

        ReferenceResult ref = new ReferenceResult();
        ref.setId(refId);

        Outcome outcome = new Outcome();
        outcome.setCode("END");
        outcome.setLabel("Process Complete");

        // record AnswerRow(String questionText, String answerText)
        QuestionnaireRunService.AnswerRow row =
                new QuestionnaireRunService.AnswerRow("Q1", "Yes");
        // record ResultView(Outcome outcome, List<AnswerRow> answerRows)
        QuestionnaireRunService.ResultView view =
                new QuestionnaireRunService.ResultView(outcome, List.of(row));

        when(referenceResultRepository.findById(refId)).thenReturn(java.util.Optional.of(ref));
        when(runService.buildResultView(ref)).thenReturn(view);

        mockMvc.perform(get("/questionnaire/result")
                        .param("referenceResultId", refId.toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("questionnaire/result"))
                .andExpect(model().attribute("outcome", outcome))
                .andExpect(model().attribute("answerLogs", List.of(row)))
                .andExpect(model().attribute("homeUrl", "/home/hospital"));

        verify(referenceResultRepository).findById(refId);
        verify(runService).buildResultView(ref);
    }

    @Test
    void resetLogs_deletesAnswerLogsAndRedirects() throws Exception {
        UUID questionnaireId = UUID.randomUUID();

        mockMvc.perform(post("/questionnaire/admin/{id}/reset-logs", questionnaireId.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/edit/questionnaire/" + questionnaireId));

        verify(answerLogRepository).deleteByAnswer_Question_Questionnaire_Id(questionnaireId);
    }

    @Test
    void cancelRun_callsServiceAndRedirectsHome() throws Exception {
        UUID refId = UUID.randomUUID();

        ReferenceResult ref = new ReferenceResult();
        ref.setId(refId);

        when(referenceResultRepository.findById(refId)).thenReturn(java.util.Optional.of(ref));

        mockMvc.perform(post("/questionnaire/cancel")
                        .param("referenceResultId", refId.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/home/hospital"));

        verify(referenceResultRepository).findById(refId);
        verify(runService).cancelRun(ref);
    }
}
