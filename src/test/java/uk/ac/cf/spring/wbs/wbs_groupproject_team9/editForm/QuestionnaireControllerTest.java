package uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm;

import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.dto.QuestionnaireDTO;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.dto.QuestionDTO;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.dto.AnswerDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(QuestionnaireController.class)
@AutoConfigureMockMvc
public class QuestionnaireControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private QuestionnaireService questionnaireService;

    @Autowired
    private ObjectMapper objectMapper;

    // Checks that a valid questionnaire is saved successfully
    @Test
    @WithMockUser(username = "labuser", roles = "LAB_WORKER")
    public void SaveQuestionnaireSuccessfully() throws Exception {
        // create a valid questionnaire
        QuestionnaireDTO form = new QuestionnaireDTO();
        form.setName("Integration Test Quiz");
        form.setCategoryName("Test Category");

        // create a simple question
        QuestionDTO question = new QuestionDTO();
        question.setQuestionText("Test Question?");
        AnswerDTO answerOne = new AnswerDTO(); answerOne.setAnswerText("Yes");
        AnswerDTO answerTwo = new AnswerDTO(); answerTwo.setAnswerText("No");
        question.setAnswers(List.of(answerOne, answerTwo));
        form.setQuestions(List.of(question));

        // mock service to do nothing
        doNothing().when(questionnaireService).saveQuestionnaire(form);

        // send the request
        mvc.perform(post("/api/questionnaire/save")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(form)))
                .andExpect(status().isOk())
                .andExpect(content().string("Saved successfully"));
    }

    // Checks that if there is missing data, then a error is returned
    @Test
    @WithMockUser(username = "labuser", roles = "LAB_WORKER")
    public void FailForInvalidData() throws Exception {
        // create questionnaire with missing name
        QuestionnaireDTO form = new QuestionnaireDTO();

        // send the request
        mvc.perform(post("/api/questionnaire/save")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(form)))
                .andExpect(status().isBadRequest());
    }

    // Checks that a questionnaire is returned when it exists
    @Test
    @WithMockUser(username = "labuser", roles = "LAB_WORKER")
    public void getQuestionnaire() throws Exception {
        QuestionnaireDTO dto = new QuestionnaireDTO();
        dto.setName("Found Quiz");
        dto.setCategoryName("Cat1");

        when(questionnaireService.getQuestionnaireByCategory("Cat1")).thenReturn(dto);

        mvc.perform(get("/api/questionnaire/Cat1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Found Quiz"));
    }

    // Checks that a error is shown when the questionnaire does not exist
    @Test
    @WithMockUser(username = "labuser", roles = "LAB_WORKER")
    public void getQuestionnaireNotFound() throws Exception {
        when(questionnaireService.getQuestionnaireByCategory("Unknown")).thenReturn(null);

        mvc.perform(get("/api/questionnaire/Unknown"))
                .andExpect(status().isNotFound());
    }

    // Checks that a questionnaire is deleted successfully
    @Test
    @WithMockUser(username = "labuser", roles = "LAB_WORKER")
    public void deleteQuestionnaire() throws Exception {
        doNothing().when(questionnaireService).deleteQuestionnaireAndCategory("Cat1");

        mvc.perform(delete("/api/questionnaire/delete/Cat1").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string("Deleted successfully"));
    }

}
