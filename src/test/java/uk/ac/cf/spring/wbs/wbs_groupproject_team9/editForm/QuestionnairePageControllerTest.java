package uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(QuestionnairePageController.class)
public class QuestionnairePageControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private QuestionnaireService questionnaireService;

    // Tests that the page loads for a logged in user
    @Test
    @WithMockUser(username = "labuser", roles = "LAB_WORKER")
    public void showEditForm() throws Exception {
        mvc.perform(get("/edit-form"))
                .andExpect(status().isOk())
                .andExpect(view().name("editForm/edit-form"));
    }
}