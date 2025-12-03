package uk.ac.cf.spring.wbs.wbs_groupproject_team9.hospitalAdmin;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@ActiveProfiles("dev")
public class HospitalAdminIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    // Pass, full end to end test
    @Test
    @WithMockUser(username = "admin@wbs.wales", roles = "HOSPITAL_ADMIN")
    void EndToEndAddingStaff() throws Exception {
        // Send a real POST request to add a staff member
        mockMvc.perform(post("/hospital-admin/add")
                        .with(csrf())
                        .param("firstName", "Testing")
                        .param("lastName", "User")
                        .param("email", "integration@test.com")
                        .param("role", "HOSPITAL_USER"))
                .andExpect(status().is3xxRedirection());
    }
}