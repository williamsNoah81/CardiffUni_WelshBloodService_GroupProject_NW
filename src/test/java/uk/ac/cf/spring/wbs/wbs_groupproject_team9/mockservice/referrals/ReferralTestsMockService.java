package uk.ac.cf.spring.wbs.wbs_groupproject_team9.mockservice.referrals;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.referrals.Referral;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.referrals.ReferralService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
public class ReferralTestsMockService {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ReferralService referralService;

//    @Test
//    public void shouldGenerateCode() throws Exception {
//
//        given(referralService.generateCode()).willReturn("abcdef");
//
//        MvcResult when = mvc
//                .perform(post("/lab/referral")
//                .requestAttr("referral", new Referral("Hospital C"))
//
//        MvcResult result = mvc
//                .perform(get("/lab/referral"))
//                .andDo(print())
//                .andExpect(status().isOk())
//                .andReturn();
//
//        String content = result.getResponse().getContentAsString();
//
//        assertTrue(content.contains("<h6 class=\"card-subtitle mb-2 text-muted\">abcdef</h6>"));
//    }
}
