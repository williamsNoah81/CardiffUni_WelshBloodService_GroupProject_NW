package uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.QuestionnaireRepository;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Questionnaire;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.model.ReferenceResult;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.model.Outcome;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.repository.AnswerLogRepository;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.repository.ReferenceResultRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(QuestionnaireRunController.class)
@AutoConfigureMockMvc(addFilters = false)
class QuestionnaireRunControllerExtraTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private QuestionnaireRepository questionnaireRepository;

    @MockitoBean
    private ReferenceResultRepository referenceResultRepository;

    @MockitoBean
    private AnswerLogRepository answerLogRepository;

    @MockitoBean
    private QuestionnaireRunService runService;

    /**
     * GET /questionnaire/categories
     * - Default mode = "EDUCATIONAL"
     * - Return to the view "questionnaire/categories"
     */
    @Test
    @WithMockUser(username = "user", password = "abc", roles = "HOSPITAL_USER")
    void showCategories_usesDefaultModeAndReturnsView() throws Exception {
        Questionnaire q = new Questionnaire();
        q.setId(UUID.randomUUID());
        q.setName("ABO Check");

        when(questionnaireRepository.findAllWithQuestions())
                .thenReturn(List.of(q));

        mockMvc.perform(get("/questionnaire/categories"))
                .andExpect(status().isOk())
                .andExpect(view().name("questionnaire/categories"))
                .andExpect(model().attributeExists("questionnaires"))
                .andExpect(model().attribute("mode", "EDUCATIONAL"));

        verify(questionnaireRepository).findAllWithQuestions();
    }

    /**
     * GET /questionnaire/result
     * - Use `runService.buildResultView(ref)` to build the result view
     * - Put outcome / answerLogs / homeUrl into the model
     */
    @Test
    @WithMockUser(username = "user", password = "abc", roles = "HOSPITAL_USER")
    void showResult_usesServiceResultViewAndRendersTemplate() throws Exception {
        UUID refId = UUID.randomUUID();
        ReferenceResult ref = new ReferenceResult();
        ref.setId(refId);

        when(referenceResultRepository.findById(refId))
                .thenReturn(Optional.of(ref));

        Outcome outcome = new Outcome();
        outcome.setCode("END");
        outcome.setLabel("Finished");

        QuestionnaireRunService.AnswerRow row =
                new QuestionnaireRunService.AnswerRow("Q1", "A1");

        QuestionnaireRunService.ResultView view =
                new QuestionnaireRunService.ResultView(outcome, List.of(row));

        when(runService.buildResultView(ref)).thenReturn(view);

        mockMvc.perform(get("/questionnaire/result")
                        .param("referenceResultId", refId.toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("questionnaire/result"))
                .andExpect(model().attribute("outcome", outcome))
                .andExpect(model().attributeExists("answerLogs"))
                .andExpect(model().attribute("homeUrl", "/home/hospital"));

        verify(referenceResultRepository).findById(refId);
        verify(runService).buildResultView(ref);
    }

    /**
     * POST /questionnaire/cancel
     * - Loading ReferenceResult
     * - Call runService.cancelRun(ref)
     * - Redirect to /home/hospital
     */
    @Test
    void cancelRun_loadsRefAndDelegatesToService() throws Exception {
        UUID refId = UUID.randomUUID();
        ReferenceResult ref = new ReferenceResult();
        ref.setId(refId);

        when(referenceResultRepository.findById(refId))
                .thenReturn(Optional.of(ref));

        mockMvc.perform(post("/questionnaire/cancel")
                        .param("referenceResultId", refId.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/home/hospital"));

        verify(referenceResultRepository).findById(refId);
        verify(runService).cancelRun(ref);
    }

    /**
     * POST /questionnaire/answer，action = "back"
     * - Call the function "runService.goBackOneQuestion(ref)"
     * - Redirect back to the "test" page
     */
    @Test
    void handleAnswer_withBackAction_callsGoBackAndRedirects() throws Exception {
        UUID refId = UUID.randomUUID();
        UUID questionId = UUID.randomUUID();

        ReferenceResult ref = new ReferenceResult();
        ref.setId(refId);

        when(referenceResultRepository.findById(refId))
                .thenReturn(Optional.of(ref));

        mockMvc.perform(post("/questionnaire/answer")
                        .param("referenceResultId", refId.toString())
                        .param("questionId", questionId.toString())
                        .param("action", "back"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/questionnaire/test?referenceResultId=" + refId));

        verify(runService).goBackOneQuestion(ref);
        verify(runService, never()).submitAnswer(any(), any(), any());
    }

    /**
     * POST /questionnaire/answer, with missing 'answerId' and 'action'! = back
     * - not calling the function "submitAnswer"
     * - Redirect back to the "test" page
     */
    @Test
    void handleAnswer_missingAnswerId_redirectsBackWithoutSubmitting() throws Exception {
        UUID refId = UUID.randomUUID();
        UUID questionId = UUID.randomUUID();

        ReferenceResult ref = new ReferenceResult();
        ref.setId(refId);

        when(referenceResultRepository.findById(refId))
                .thenReturn(Optional.of(ref));

        mockMvc.perform(post("/questionnaire/answer")
                        .param("referenceResultId", refId.toString())
                        .param("questionId", questionId.toString())
                        .param("action", "next"))   // No answerId
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/questionnaire/test?referenceResultId=" + refId));

        verify(runService, never()).submitAnswer(any(), any(), any());
    }

    /**
     * POST /questionnaire/answer, normal submission and return of outcomeCode,
     * - It should be redirected to the "result" page
     */
    @Test
    void handleAnswer_finishedOutcome_redirectsToResult() throws Exception {
        UUID refId = UUID.randomUUID();
        UUID questionId = UUID.randomUUID();
        UUID answerId = UUID.randomUUID();

        ReferenceResult ref = new ReferenceResult();
        ref.setId(refId);

        when(referenceResultRepository.findById(refId))
                .thenReturn(Optional.of(ref));
        when(runService.submitAnswer(ref, questionId, answerId))
                .thenReturn("END");

        mockMvc.perform(post("/questionnaire/answer")
                        .param("referenceResultId", refId.toString())
                        .param("questionId", questionId.toString())
                        .param("answerId", answerId.toString())
                        .param("action", "next"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/questionnaire/result?referenceResultId=" + refId));

        verify(runService).submitAnswer(ref, questionId, answerId);
    }
}
