package uk.ac.cf.spring.wbs.wbs_groupproject_team9.createHospitalReferral;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.config.http.MatcherType.mvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class ReferralUnitTests {

    @Autowired
    private MockMvc mvc;

    @Test
    @WithMockUser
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
}
