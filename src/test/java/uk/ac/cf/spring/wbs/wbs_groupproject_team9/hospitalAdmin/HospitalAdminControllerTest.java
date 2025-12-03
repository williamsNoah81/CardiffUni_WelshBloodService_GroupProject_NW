package uk.ac.cf.spring.wbs.wbs_groupproject_team9.hospitalAdmin;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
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

    // Pass, admin page loads when user has right roles
    @Test
    @WithMockUser(username = "admin@wbs.wales", roles = "HOSPITAL_ADMIN")
    public void AdminPageLoadsForAdmin() throws Exception {
        given(hospitalAdminService.getStaffForHospitalAdmin("admin@wbs.wales"))
                .willReturn(Collections.emptyList());

        mvc.perform(get("/hospital-admin"))
                .andExpect(status().isOk())
                .andExpect(view().name("hospitalAdmin/hospitalAdmin"))
                .andExpect(model().attributeExists("staffForm"))
                .andExpect(model().attributeExists("staffList"));
    }

    // Fail, adding new staff with invalid data
    @Test
    @WithMockUser(username = "admin@wbs.wales", roles = "HOSPITAL_ADMIN")
    public void AddStaffInvalidData() throws Exception {
        mvc.perform(post("/hospital-admin/add")
                        .with(csrf())
                        .param("firstName", "")
                        .param("email", "not-an-email"))
                .andExpect(status().isOk())
                .andExpect(view().name("hospitalAdmin/hospitalAdmin"))
                .andExpect(model().attributeHasFieldErrors("staffForm", "firstName"))
                .andExpect(model().attributeHasFieldErrors("staffForm", "email"));
    }

    // Pass, adding staff with valid data and redirects
    @Test
    @WithMockUser(username = "admin@wbs.wales", roles = "HOSPITAL_ADMIN")
    public void AddStaffValidData() throws Exception {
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

    // Fail, editing staff with invalid data
    @Test
    @WithMockUser(username = "admin@wbs.wales", roles = "HOSPITAL_ADMIN")
    public void EditStaffInvalidData() throws Exception {
        mvc.perform(post("/hospital-admin/edit")
                        .with(csrf())
                        .param("id", "123")
                        .param("firstName", "")
                        .param("email", "invalid-email"))
                .andExpect(status().isOk())
                .andExpect(view().name("hospitalAdmin/hospitalAdmin"))
                .andExpect(model().attributeHasFieldErrors("editForm", "firstName"))
                .andExpect(model().attributeExists("showEditModal"));
    }

    // Pass, editing staff with valid data
    @Test
    @WithMockUser(username = "admin@wbs.wales", roles = "HOSPITAL_ADMIN")
    public void EditStaffValidData() throws Exception {
        given(hospitalAdminService.updateStaffMember(anyString(), anyString(), anyString(), anyString(), anyBoolean(), anyString()))
                .willReturn(null);
        // Mock the lookup of the users ID
        given(hospitalAdminService.getUserIdByEmail(anyString())).willReturn("999");

        // Send edit request
        mvc.perform(post("/hospital-admin/edit")
                        .with(csrf())
                        .param("id", "123")
                        .param("firstName", "Test-name")
                        .param("lastName", "Test-Surname")
                        .param("email", "test@test.com")
                        .param("resetPassword", "false"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/hospital-admin"))
                .andExpect(flash().attributeExists("successMessage"));
    }

    // Fail, editing staffs shows error when a exception is thrown
    @Test
    @WithMockUser(username = "admin@wbs.wales", roles = "HOSPITAL_ADMIN")
    public void EditStaffServiceError() throws Exception {
        // Force the update to throw an exception
        given(hospitalAdminService.updateStaffMember(anyString(), anyString(), anyString(), anyString(), anyBoolean(), anyString()))
                .willThrow(new RuntimeException("Update failed"));

        // Send the valid data
        mvc.perform(post("/hospital-admin/edit")
                        .with(csrf())
                        .param("id", "123")
                        .param("firstName", "Jane")
                        .param("lastName", "Test")
                        .param("email", "test@test.com"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/hospital-admin"))
                .andExpect(flash().attributeExists("errorMessage"));
    }

    // Pass, deleting staff works and redirects
    @Test
    @WithMockUser(username = "admin@wbs.wales", roles = "HOSPITAL_ADMIN")
    public void DeleteStaff() throws Exception {
        mvc.perform(post("/hospital-admin/delete")
                        .with(csrf())
                        .param("email", "delete@test.com"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/hospital-admin"));

        // Ensure the method was called
        verify(hospitalAdminService).removeStaffMember(eq("delete@test.com"), anyString());
    }

    // Fail, deleting staff shows error when service throws exception
    @Test
    @WithMockUser(username = "admin@wbs.wales", roles = "HOSPITAL_ADMIN")
    public void DeleteMemberServiceError() throws Exception {
        doThrow(new RuntimeException("Delete failed"))
                .when(hospitalAdminService).removeStaffMember(anyString(), anyString());

        mvc.perform(post("/hospital-admin/delete")
                        .with(csrf())
                        .param("email", "delete@test.com"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/hospital-admin"));
    }
}