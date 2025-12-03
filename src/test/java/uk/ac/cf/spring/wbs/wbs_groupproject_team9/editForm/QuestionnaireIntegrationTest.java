package uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.dto.AnswerDTO;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.dto.QuestionDTO;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.dto.QuestionnaireDTO;
import java.util.List;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// this is a full integration test for all layers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("dev")
public class QuestionnaireIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper objectMapper;

    // this test checks the full flow from controller to database
    @Test
    @WithMockUser(username = "lab_admin", roles = "LAB_WORKER")
    public void shouldPersistQuestionnaireThroughAllLayers() throws Exception {
        // create questionnaire
        QuestionnaireDTO form = new QuestionnaireDTO();
        form.setName("Integration Full Test");
        form.setCategoryName("Integration test");

        // create one question
        QuestionDTO question = new QuestionDTO();
        question.setQuestionText("Test question?");

        // create answers
        AnswerDTO answerYes = new AnswerDTO();
        answerYes.setAnswerText("Yes");
        AnswerDTO answerNo = new AnswerDTO();
        answerNo.setAnswerText("No");
        question.setAnswers(List.of(answerYes, answerNo));
        form.setQuestions(List.of(question));

        // send request to controller
        mvc.perform(post("/api/questionnaire/save")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(form)))
                .andExpect(status().isOk())
                .andExpect(content().string("Saved successfully"));
    }
}
