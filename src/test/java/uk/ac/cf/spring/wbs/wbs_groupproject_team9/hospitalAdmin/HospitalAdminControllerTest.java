package uk.ac.cf.spring.wbs.wbs_groupproject_team9.hospitalAdmin;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.util.Collections;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(hospitalAdminPageController.class)
public class HospitalAdminControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private HospitalAdminService hospitalAdminService;

    // Test that the admin page loads when the staff list is empty
    @Test
    @WithMockUser(username = "admin@wbs.wales", roles = "HOSPITAL_ADMIN")
    public void ShowAdminPage() throws Exception {
        given(hospitalAdminService.getStaffForHospitalAdmin("admin@wbs.wales"))
                .willReturn(Collections.emptyList());

        mvc.perform(get("/hospital-admin"))
                .andExpect(status().isOk())
                .andExpect(view().name("hospitalAdmin/hospitalAdmin"))
                .andExpect(model().attributeExists("staffForm"))
                .andExpect(model().attributeExists("staffList"));
    }

    // Test that invaliad data returns a error
    @Test
    @WithMockUser(username = "admin@wbs.wales", roles = "HOSPITAL_ADMIN")
    public void FailInvalidData() throws Exception {
        mvc.perform(post("/hospital-admin/add")
                        .with(csrf())
                        .param("firstName", "")
                        .param("email", "not-an-email"))
                .andExpect(status().isOk())
                .andExpect(view().name("hospitalAdmin/hospitalAdmin"))
                .andExpect(model().attributeHasFieldErrors("staffForm", "firstName"))
                .andExpect(model().attributeHasFieldErrors("staffForm", "email"));
    }

    // Test that valid date redirects correctly
    @Test
    @WithMockUser(username = "admin@wbs.wales", roles = "HOSPITAL_ADMIN")
    public void RedirectAfterSubmit() throws Exception {
        mvc.perform(post("/hospital-admin/add")
                        .with(csrf())
                        .param("firstName", "Valid")
                        .param("lastName", "Name")
                        .param("email", "valid@wbs.wales")
                        .param("role", "HOSPITAL_USER"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/hospital-admin"))
                .andExpect(flash().attributeExists("createdUser"));
    }
}