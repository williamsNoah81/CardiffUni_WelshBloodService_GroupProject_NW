package uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewAllReferrals;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequestMapping("/lab")
public class ViewAllController {

    @GetMapping("/view-all-referrals")
    public ModelAndView viewAllReferrals() {
        ModelAndView mav = new ModelAndView("/viewAllReferrals/viewAllReferrals");
        return mav;
    }
}
