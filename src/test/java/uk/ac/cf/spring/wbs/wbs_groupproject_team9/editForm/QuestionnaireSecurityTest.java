package uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.dto.QuestionnaireDTO;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// this test checks security rules for saving questionnaires
@SpringBootTest
@AutoConfigureMockMvc
public class QuestionnaireSecurityTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper objectMapper;

    // this test checks that a hospital user cannot save a questionnaire
    @Test
    @WithMockUser(username = "hosp_user", roles = "HOSPITAL_USER")
    public void shouldDenySaveAccessToHospitalUser() throws Exception {
        // create questionnaire
        QuestionnaireDTO form = new QuestionnaireDTO();
        form.setName("Test Questionnaire");

        // try to save with bad role
        mvc.perform(post("/api/questionnaire/save")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(form)))
                .andExpect(status().isForbidden());
    }

    // this test checks that an unauthenticated user is blocked
    @Test
    public void shouldDenySaveAccessToUnauthenticatedUser() throws Exception {
        // create questionnaire
        QuestionnaireDTO form = new QuestionnaireDTO();
        form.setName("Test questionnaire");

        // try to save without login
        mvc.perform(post("/api/questionnaire/save")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(form)))
                .andExpect(status().is3xxRedirection()); // redirects to login page
    }
}
