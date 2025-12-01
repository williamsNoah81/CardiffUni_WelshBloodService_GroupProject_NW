package uk.ac.cf.spring.wbs.wbs_groupproject_team9.hospitalAdmin;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class hospitalAdminPageController {

    @GetMapping("/hospital-admin")
    public String showHospitalAdmin(Model model) {
        return "hospitalAdmin/hospitalAdmin";
    }
}
