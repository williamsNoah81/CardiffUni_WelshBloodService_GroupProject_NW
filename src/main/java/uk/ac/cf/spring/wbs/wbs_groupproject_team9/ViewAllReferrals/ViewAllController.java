package uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewAllReferrals;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.createHospitalReferrals.Referral;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.createHospitalReferrals.ReferralService;

import java.util.List;

@Controller
@RequestMapping("/lab")
public class ViewAllController {

    private final ViewAllService viewAllService;

    public ViewAllController(ViewAllService vaService) {this.viewAllService = vaService;}


    @GetMapping("/view-all-referrals")
    public ModelAndView viewAllReferrals() {
        ModelAndView mav = new ModelAndView("/viewAllReferrals/viewAllReferrals");

        List<ViewAllDTO> referrals = viewAllService.getListOfReferrals();
        mav.addObject("referrals", referrals);
        return mav;
    }
}
