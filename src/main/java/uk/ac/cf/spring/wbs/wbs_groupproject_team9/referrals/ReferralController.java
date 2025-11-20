package uk.ac.cf.spring.wbs.wbs_groupproject_team9.referrals;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class ReferralController {

    private ReferralService referralService;

    @GetMapping({"/lab/referral"})
    public ModelAndView referralPageLab() {
        ModelAndView mav = new ModelAndView("referrals/ReferralLab");
        Referral ref = new Referral("h","a");
        String code = referralService.generateCode(ref);
        mav.addObject("code", code);
        return mav;
    }

    @GetMapping({"hospital/referral"})
    public ModelAndView referralPageHospital() {
        return new ModelAndView("referrals/ReferralHospital");
    }
}
