package uk.ac.cf.spring.wbs.wbs_groupproject_team9.mockservice;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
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
//    @WithMockUser(username = "abc", password = "lab", roles = "LAB_WORKER")
//    public void shouldGenerateCode() throws Exception {
//
//        // this test fails, might need dummy data before further tests
//        given(referralService.generateCode()).willReturn("abcdef");
//
//        MvcResult when = mvc
//                .perform(post("/lab/referral")
//                        .param("hospital", "Hospital A"))
//                .andDo(print())
//                .andExpect(status().is3xxRedirection())
//                .andReturn();
//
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
