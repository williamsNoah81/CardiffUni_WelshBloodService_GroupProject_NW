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
import static org.mockito.Mockito.doNothing;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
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
    public void shouldSaveQuestionnaireSuccessfully() throws Exception {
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
    public void shouldReturnBadRequestForInvalidData() throws Exception {
        // create questionnaire with missing name
        QuestionnaireDTO form = new QuestionnaireDTO();

        // send the request
        mvc.perform(post("/api/questionnaire/save")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(form)))
                .andExpect(status().isBadRequest());
    }
}
