package uk.ac.cf.spring.wbs.wbs_groupproject_team9.login;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class RegistrationTests {
    @Autowired
    private MockMvc mvc;

    @Test
    public void shouldShowSignupFormWhenAnonymous() throws Exception {
        mvc.perform(get("/signup"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(view().name("login/signup"));
    }

    @Test
    public void shouldReturnToFormWhenPasswordIsInvalid() throws Exception {
        mvc.perform(post("/signup")
                        .param("firstName", "Test")
                        .param("lastName", "User")
                        .param("email", "testuser@email.com")
                        .param("password", "123")
                        .param("role", "LAB_WORKER")
                        .with(csrf()))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(view().name("login/signup"))
                .andExpect(model().attributeHasFieldErrors("registrationForm", "password"));
    }

    @Test
    public void shouldFailWhenNoRoleSelected() throws Exception {
        mvc.perform(post("/signup")
                .param("firstName", "Test")
                .param("lastName", "User")
                .param("email", "testuser@email.com")
                .param("password", "password123")
                .with(csrf()))
                .andDo(print())
                .andExpect(model().attributeHasFieldErrors("registrationForm", "role"));
    }

    @Test
    public void shouldRedirectToLoginAfterValidRegistration() throws Exception {
        String uniqueEmail = "testuser" + java.util.UUID.randomUUID() + "@email.com";
        mvc.perform(post("/signup")
                .param("firstName", "Test")
                .param("lastName", "User")
                .param("email", uniqueEmail)
                .param("password", "password123")
                .param("role", "LAB")
                .with(csrf()))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }





}
