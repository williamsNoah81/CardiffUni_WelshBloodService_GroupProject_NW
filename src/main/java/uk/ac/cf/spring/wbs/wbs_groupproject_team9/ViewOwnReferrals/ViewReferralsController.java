package uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewOwnReferrals;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewOwnReferrals.DTO.ViewAllReferralsDTO;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewOwnReferrals.DTO.ViewOwnReferralsDTO;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.login.UserRepositoryJPA;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.login.entity.User;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/hospital")
public class ViewReferralsController {

    private final ViewReferralsServiceImpl vorService;
    private final UserRepositoryJPA userRepository;

    public ViewReferralsController(ViewReferralsServiceImpl vorService, UserRepositoryJPA userRepository) {
        this.vorService = vorService;
        this.userRepository = userRepository;
    }



    @GetMapping("/view-own-referrals")
    public String showViewOwnReferrals(Model model, Principal principal, HttpSession session){

        List<ViewOwnReferralsDTO> referralsList = vorService.getListOfUsersReferrals(UUID.fromString(session.getAttribute("userId").toString()));

        model.addAttribute("UserReferrals", referralsList);

        return "/viewReferrals/viewOwnReferrals";
    }

    @GetMapping("/view-own-educational-referrals")
    public String showViewOwnEducationnalReferrals(Model model, Principal principal, HttpSession session){
        List<ViewOwnReferralsDTO> referralsList = vorService.getListOfUserEducationalReferrals(UUID.fromString(session.getAttribute("userId").toString()));
        model.addAttribute("UserReferrals", referralsList);
        return "/viewReferrals/viewOwnEducationalReferrals";
    }

    @GetMapping("view-all-referrals")
    public String showViewAllReferrals(Model model, Principal principal, HttpSession session){
        User user = userRepository.findById(UUID.fromString(session.getAttribute("userId").toString())).orElseThrow();
        List<ViewAllReferralsDTO> referralsList = vorService.getListOfAllReferralsForHospitalCode(user.getReferenceCode());
        model.addAttribute("AllReferrals", referralsList);
        return "/viewReferrals/viewAllReferrals";
    }

    @GetMapping("view-all-educational-referrals")
    public String showViewAllEducationalReferrals(Model model, Principal principal, HttpSession session){
        User user = userRepository.findById(UUID.fromString(session.getAttribute("userId").toString())).orElseThrow();
        List<ViewAllReferralsDTO> referralsList = vorService.getListOfAllEducationalReferralsForHospitalCode(user.getReferenceCode());
        model.addAttribute("AllReferrals", referralsList);
        return "/viewReferrals/viewAllEducationalReferrals";
    }


}
