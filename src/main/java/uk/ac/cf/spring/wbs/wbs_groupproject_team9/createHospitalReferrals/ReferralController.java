package uk.ac.cf.spring.wbs.wbs_groupproject_team9.createHospitalReferrals;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.security.Principal;
import java.util.List;

@Slf4j
@Controller
//@RequestMapping("/lab")
public class ReferralController {

    // Create logger
    private static final Logger logging = LoggerFactory.getLogger(ReferralController.class);

    private final ReferralService referralService;

    public ReferralController(ReferralService referralService) {this.referralService = referralService;}

    @GetMapping("/lab/referral")
    public ModelAndView createReferral() {
        //gets the page to add a new hospital

        ModelAndView mav = new ModelAndView("createHospitalReferrals/CreateHospital");
        mav.addObject("referral", new Referral());
        return  mav;
    }

    @PostMapping("/lab/referral")
    public ModelAndView createReferral(@Valid @ModelAttribute Referral referral,
                                       BindingResult bindingResult,
                                       Model model,
                                       Principal principal) {
        String username = (principal != null) ? principal.getName() : "Unknown";
        //posts new hospital to database

        ModelAndView mav;
        //checks if there are errors in the name before adding to database
        if (bindingResult.hasErrors()) {
            mav = new ModelAndView("createHospitalReferrals/CreateHospital", model.asMap());
        } else {
            Referral newReferral = new Referral(
                    referral.getHospital()
            );
            //code is generated within .saveReferral()
            referralService.saveReferral(newReferral);
            //logs the name of the hospital, user and the code generated for a new hospital
            logging.info("A new hospital, '{}' , has been referred by user '{}'", newReferral.getHospital(), username);
            logging.info("The code, '{}' has been generated for '{}' during creation by user '{}'", newReferral.getCode(), newReferral.getHospital(), username);
            mav = new ModelAndView("redirect:lab/hospitalDirectory");
        }
        return mav;
    }

    @GetMapping({"/lab/generate"})
    public ModelAndView referralPageLab(@RequestParam(name="hospital", required = false)String thisHospital) {
        //Initial page made for generating codes, no longer in use
        //Could be deleted in the future, but will be used for analysis

        ModelAndView mav = new ModelAndView("createHospitalReferrals/ReferralLab");
        String code;
        if(thisHospital != null) {
            code = referralService.getReferral(thisHospital).getCode();
        } else {
            code = "";
        }
        mav.addObject("code", code);

        List<Referral> referrals = referralService.getAllReferrals();
        mav.addObject("referrals", referrals);
        mav.addObject("thisRef", new Referral());
        return mav;
    }

    @PostMapping({"/lab/generate"})
    public ModelAndView generateCodeForHospital (@ModelAttribute("referral") Referral referral, Principal principal) {
        String username = (principal != null) ? principal.getName() : "Unknown";

        //Initial page made for generating codes, no longer in use
        //Could be deleted in the future, but will be used for analysis

        String hospitalName = referral.getHospital();
        //logs who is trying to generate a code for a hospital
        logging.info("User, '{}' is trying to generate a code for hospitalName: '{}'",username, hospitalName);
        if(hospitalName == null || hospitalName.equals("Choose")) {
            return new ModelAndView("redirect:/lab/generate");
        } else {
            Referral ref = referralService.getReferral(hospitalName);
            if (ref.getCode().isEmpty()) {
                referralService.saveReferral(ref);
                //logs who has generated a code
                logging.info("User, '{}', has generated code, '{}', for hospital, '{}'",username, ref.getCode(), ref.getHospital());
            }
            return new ModelAndView("redirect:/lab/generate?hospital=" + hospitalName);
        }
    }

}
