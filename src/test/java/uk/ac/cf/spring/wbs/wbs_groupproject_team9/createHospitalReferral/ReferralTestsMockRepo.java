package uk.ac.cf.spring.wbs.wbs_groupproject_team9.createHospitalReferral;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.createHospitalReferrals.Referral;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.createHospitalReferrals.ReferralRepository;


import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class ReferralTestsMockRepo {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ReferralRepository refRepository;

    //gets one hospital from generate page
    @Test
    @WithMockUser(username = "abc", password = "lab", roles = "LAB_WORKER")
    public void shouldGetOneHospital() throws Exception {

        Referral ref = new Referral("h");

        given(refRepository.getAllReferrals()).willReturn(List.of(ref));

        MvcResult result = mvc
                .perform(get("/lab/generate"))
                .andDo(print())
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();

        assertTrue(content.contains("h</option>"));
    }

    //gets two hospitals from generate page
    @Test
    @WithMockUser(username = "abc", password = "lab", roles = "LAB_WORKER")
    public void shouldGetMultipleHospitals() throws Exception {

        List <Referral> refs = List.of(new Referral("h"),  new Referral("a")) ;

        given(refRepository.getAllReferrals()).willReturn(refs);

        MvcResult result = mvc
                .perform(get("/lab/generate"))
                .andDo(print())
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();

        assertTrue(content.contains("h</option>"));
        assertTrue(content.contains("a</option>"));
    }

}
