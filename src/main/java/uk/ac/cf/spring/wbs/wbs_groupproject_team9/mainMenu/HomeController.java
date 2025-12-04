package uk.ac.cf.spring.wbs.wbs_groupproject_team9.mainMenu;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Controller
@RequestMapping("/home")
public class HomeController {

    @GetMapping("/hospital")
    public String hospitalHomePage(Model model, HttpSession session){

        String userRole = session.getAttribute("userRole").toString();
        System.out.println(userRole);
        model.addAttribute("userRole", userRole);

        return "/main/hospitalHome";
    }

    @GetMapping("/lab")
    public String labHomePage(){
        return "/main/labHome";
    }

}
