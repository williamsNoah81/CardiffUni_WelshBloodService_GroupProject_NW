package uk.ac.cf.spring.wbs.wbs_groupproject_team9.login;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class LoginTests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String uniqueLabEmail;
    private String uniqueHospitalEmail;

    @BeforeEach
    public void setUpUniqueUsers() {
        uniqueLabEmail = "lab_" + UUID.randomUUID() + "@example.com";
        uniqueHospitalEmail = "hosp_" + UUID.randomUUID() + "@example.com";

        userRepository.registerUser(
                "Lab", "User", uniqueLabEmail,
                passwordEncoder.encode("password"),
                "LAB_WORKER", null
        );
        userRepository.registerUser(
                "Hospital", "User", uniqueHospitalEmail,
                passwordEncoder.encode("password"),
                "HOSPITAL_USER", "A5u8GB"
        );
    }

    @Test
    public void shouldRedirectToLabHome() throws Exception {
        mvc.perform(post("/login")
                .param("username", uniqueLabEmail)
                .param("password", "password")
                .param("role", "LAB")
                .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/home/lab"));
    }

    @Test
    public void shouldRedirectToHospitalHome() throws Exception {
        mvc.perform(post("/login")
                        .param("username", uniqueHospitalEmail)
                        .param("password", "password")
                        .param("role", "HOSPITAL")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/home/hospital"));
    }

    @Test
    public void shouldFailWhenLabWorkerSelectsHospitalRole() throws Exception {
        mvc.perform(post("/login")
                        .param("username", uniqueLabEmail)
                        .param("password", "password")
                        .param("role", "HOSPITAL")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error=role_mismatch"));
    }

    @Test
    public void shouldFailWhenHospitalUserSelectsLabRole() throws Exception {
        mvc.perform(post("/login")
                        .param("username", uniqueHospitalEmail)
                        .param("password", "password")
                        .param("role", "LAB")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error=role_mismatch"));
    }

    @Test
    @WithMockUser(username = "mock_lab", roles = "LAB_WORKER")
    public void shouldDenyHospitalAccessForLabWorker() throws Exception {
        mvc.perform(get("/home/hospital"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "mock_hospital", roles = "HOSPITAL_USER")
    public void shouldDenyLabAccessForHospitalUser() throws Exception {
        mvc.perform(get("/home/lab"))
                .andExpect(status().isForbidden());
    }
}
