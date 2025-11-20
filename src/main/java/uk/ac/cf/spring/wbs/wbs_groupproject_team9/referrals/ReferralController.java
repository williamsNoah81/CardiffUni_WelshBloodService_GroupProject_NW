package uk.ac.cf.spring.wbs.wbs_groupproject_team9.referrals;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class ReferralController {


    @GetMapping({"/lab/referral"})
    public ModelAndView referralPageLab() {
        ModelAndView mav = new ModelAndView("referrals/ReferralLab");

        return mav;
    }

    @GetMapping({"hospital/referral"})
    public ModelAndView referralPageHospital() {
        return new ModelAndView("referrals/ReferralHospital");
    }
}
