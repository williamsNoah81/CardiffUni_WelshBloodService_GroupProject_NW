package uk.ac.cf.spring.wbs.wbs_groupproject_team9.createHospitalReferrals;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
public class ReferralController {

    private final ReferralService referralService;

    public ReferralController(ReferralService referralService) {this.referralService = referralService;}

    @GetMapping("/lab/referral")
    public ModelAndView createReferral() {
        ModelAndView mav = new ModelAndView("createHospitalReferrals/CreateHospital");
        mav.addObject("referral", new Referral());
        return  mav;
    }

    @PostMapping("lab/referral")
    public ModelAndView createReferral(@Valid @ModelAttribute Referral referral,
                                       BindingResult bindingResult,
                                       Model model) {
        ModelAndView mav;
        if (bindingResult.hasErrors()) {
            mav = new ModelAndView("createHospitalReferrals/CreateHospital", model.asMap());
        } else {
            Referral newReferral = new Referral(
                    referral.getHospital()
            );
            //code is generated within .saveReferral()
            referralService.saveReferral(newReferral);
            mav = new ModelAndView("redirect:/lab/hospitalDirectory");
        }
        return mav;
    }

    @GetMapping({"/lab/generate"})
    public ModelAndView referralPageLab(@RequestParam(name="hospital", required = false)String thisHospital) {
        ModelAndView mav = new ModelAndView("createHospitalReferrals/ReferralLab");
        String code;
        System.out.println("hospital: " + thisHospital);
        if(thisHospital != null) {
            code = referralService.getReferral(thisHospital).getCode();
        } else {
            code = "";
        }
        System.out.println(code);
        mav.addObject("code", code);

        List<Referral> referrals = referralService.getAllReferrals();
        mav.addObject("referrals", referrals);
        mav.addObject("thisRef", new Referral());
        return mav;
    }

    @PostMapping({"lab/generate"})
    public ModelAndView generateCodeForHospital (@ModelAttribute("referral") Referral referral) {
        String hospitalName = referral.getHospital();
        System.out.println("hospitalName: " + hospitalName);
        if(hospitalName == null || hospitalName.equals("Choose")) {
            return new ModelAndView("redirect:/lab/generate");
        } else {
            Referral ref = referralService.getReferral(hospitalName);
            if (ref.getCode() == null) {
                referralService.saveReferral(ref);
            }
            return new ModelAndView("redirect:/lab/generate?hospital=" + hospitalName);
        }
    }

}
