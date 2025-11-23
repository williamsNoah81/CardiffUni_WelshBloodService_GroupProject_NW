package uk.ac.cf.spring.wbs.wbs_groupproject_team9.referrals;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;
import java.util.Optional;

@Controller
public class ReferralController {

    private final ReferralService referralService;

    public ReferralController(ReferralService referralService) {this.referralService = referralService;}

    @GetMapping({"/lab/referral"})
    public ModelAndView referralPageLab(@RequestParam(name="hospital", required = false)Optional<String> thisHospital) {
        ModelAndView mav = new ModelAndView("referrals/ReferralLab");
        String code;
        if(thisHospital.isPresent()) {
            code = referralService.getReferral(thisHospital.toString()).getCode();
        } else {
            code = "";
        }

        mav.addObject("code", code);

        List<Referral> referrals = referralService.getAllReferrals();
        mav.addObject("referrals", referrals);
        return mav;
    }

    @PostMapping({"lab/referral"})
    public ModelAndView generateCodeForHospital (@ModelAttribute String hospitalName) {
        System.out.println("hospitalName: " + hospitalName);
        if(hospitalName.isEmpty()) {
            return new ModelAndView("redirect:/lab/referral");
        } else {
            Referral ref = referralService.getReferral(hospitalName);
            referralService.generateCode(ref);

            return new ModelAndView("redirect:/lab/referral?hospital=" + hospitalName);

        }
    }


    @GetMapping({"hospital/referral"})
    public ModelAndView referralPageHospital() {
        return new ModelAndView("referrals/ReferralHospital");
    }
}
