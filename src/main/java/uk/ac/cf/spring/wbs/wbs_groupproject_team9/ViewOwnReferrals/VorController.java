package uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewOwnReferrals;

import jakarta.servlet.http.HttpSession;
import org.apache.catalina.User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.support.SessionStatus;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.login.UserRepository;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.login.UserRepositoryJPA;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/hospital")
public class VorController {

    private final VorServiceImpl vorService;
    private final UserRepositoryJPA userRepository;

    public VorController(VorServiceImpl vorService, UserRepositoryJPA userRepository) {
        this.vorService = vorService;
        this.userRepository = userRepository;
    }



    @GetMapping("/view-own-referrals")
    public String showViewOwnReferrals(Model model, Principal principal, HttpSession session){

        List<VorDTO> vorDTOList = vorService.getListOfUsersReferrals(UUID.fromString(session.getAttribute("userId").toString()));

        model.addAttribute("UserReferrals", vorDTOList);

        return "/viewReferrals/viewOwnReferrals";
    }
}
