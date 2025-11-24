package uk.ac.cf.spring.wbs.wbs_groupproject_team9.mockservice.referrals;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.referrals.ReferralService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.SharedHttpSessionConfigurer.sharedHttpSession;


@SpringBootTest
@AutoConfigureMockMvc
public class ReferralTests {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ReferralService referralService;

//    @Test
//    public void shouldGenerateCode() throws Exception {
//        // Given Hospital A has no referral code
//        MvcResult mvcResult = mvc.perform(get("/lab/referral"))
//                .andDo(print())
//                .andExpect(status().isOk())
//                .andReturn();
//
//        // when generate code is pressed
//        MvcResult when = mvc
//                .perform(post("/lab/referral")
//                        .param("hospital", "Hospital A"))
//                .andDo(print())
//                .andExpect(status().is3xxRedirection())
//                .andReturn();
//
//        // then a code should be shown
//        MvcResult then = mvc
//                .perform(get("/lab/referral"))
//                .andDo(print())
//                .andExpect(status().isOk())
//                .andReturn();
//
//        String content = then.getResponse().getContentAsString();
//
//
//     content.getChars("<h6 class=\"card-subtitle mb-2 text-muted\">","</h6>",)
//        assertTrue(content.contains("[a-zA-Z0-9]{6}")
//        );
//    }
}
