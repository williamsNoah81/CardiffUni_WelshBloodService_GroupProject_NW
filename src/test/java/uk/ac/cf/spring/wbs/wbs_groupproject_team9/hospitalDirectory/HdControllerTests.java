package uk.ac.cf.spring.wbs.wbs_groupproject_team9.hospitalDirectory;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.servlet.View;

import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(HdController.class)
public class HdControllerTests {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private HdService service;
    @Autowired
    private View view;

    @Test
    @WithMockUser(username = "labuser", roles = "LAB_WORKER")
    void getAllHospitalsShouldReturn200SuccessMessageAndJsonList() throws Exception {

        HdDTO hospital1 = new HdDTO("hospital1", "122Hd4");
        List<HdDTO> hospitals = List.of(hospital1);

        given(service.getAllHospitals()).willReturn(hospitals);

        System.out.println(model().attributeExists("hospitals"));


        mvc.perform(get("/lab/hospitalDirectory"))
                .andExpect(status().isOk())
                .andExpect(view().name("/hospitalDirectory/hospitalDirectory"))
                .andExpect( model().attributeExists("hospitals") )
                .andExpect( model().attribute("hospitals", hospitals)
        );

    }

}
