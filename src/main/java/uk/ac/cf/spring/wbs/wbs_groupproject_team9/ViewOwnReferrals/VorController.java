package uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewOwnReferrals;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/hopsital")
public class VorController {

    @GetMapping("/view-own-referrals")
    public String showViewOwnReferrals(){
        return "/viewReferrals/viewOwnReferrals";
    }
}
