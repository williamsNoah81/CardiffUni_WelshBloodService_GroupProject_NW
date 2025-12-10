package uk.ac.cf.spring.wbs.wbs_groupproject_team9.createHospitalReferral;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;


import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class ReferralFullTests {

    @Autowired
    private MockMvc mvc;

    //checks that the generate code page can get the hospitals from the database
    @Test
    @WithMockUser(username = "abc", password = "lab", roles = "LAB_WORKER")
    public void shouldGetHospitals() throws Exception {
        MvcResult result = mvc
                .perform(get("/lab/generate"))
                .andDo(print())
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();

        assertTrue(content.contains("Hospital 1</option>"));
        assertTrue(content.contains("Hospital 2</option>"));
        assertTrue(content.contains("Hospital 3</option>"));
    }

    // checks that the referral page can save a new hospital
    @Test
    @WithMockUser(username = "abc", password = "lab", roles = "LAB_WORKER")
    public void shouldSaveHospital() throws Exception {

        String hospitalName = "Test Hospital";

        MvcResult when = mvc
                .perform(post("/lab/referral")
                        .with(csrf())
                        .param("hospital", hospitalName)
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andReturn();

        MvcResult result = mvc
                .perform(get("/lab/hospitalDirectory"))
                .andDo(print())
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();

        assertTrue(content.contains("Test Hospital</div>"));
    }

    // checks the getting of the create hospital page
    @Test
    @WithMockUser(username = "abc", password = "lab", roles = "LAB_WORKER")
    public void shouldGetCreateHospitalPage() throws Exception {
        MvcResult result = mvc
                .perform(get("/lab/referral"))
                .andDo(print())
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();

        assertTrue(content.contains("Create New Hospital</h2>"));
    }
}
