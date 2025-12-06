package uk.ac.cf.spring.wbs.wbs_groupproject_team9.createHospitalReferral;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.createHospitalReferrals.Referral;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.createHospitalReferrals.ReferralService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class ReferralTestsMockService {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ReferralService referralService;

    @Test
    @WithMockUser(username = "abc", password = "lab", roles = "LAB_WORKER")
    public void shouldShowHospital() throws Exception {

        Referral ref1 = new Referral("Another Hospital", "abcdef");

        given(referralService.getAllReferrals()).willReturn(
                List.of(ref1)
        );
        MvcResult result = mvc
                .perform(get("/lab/generate"))
                .andDo(print())
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();

        assertTrue(content.contains("Another Hospital</option>"));
    }

    @Test
    @WithMockUser(username = "abc", password = "lab", roles = "LAB_WORKER")
    public void shouldGenerateCode() throws Exception {

        String hospitalName = "Test Hospital";
        Referral ref = new Referral(hospitalName);
        List <Referral> refs = List.of(ref);

        given(referralService.getAllReferrals()).willReturn(refs);
        given(referralService.getReferral(ref.getHospital())).willReturn(ref);
        given(referralService.generateCode()).willReturn("123456");

        MvcResult when = mvc
                .perform(post("/lab/generate")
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
        assertTrue(content.contains("123456</span>"));
    }
}
