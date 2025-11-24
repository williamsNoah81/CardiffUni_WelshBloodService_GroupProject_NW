package uk.ac.cf.spring.wbs.wbs_groupproject_team9.mainMenu;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/Home/Hospital")
    public String hospitalHomePage(){
        return "/main/hospitalHome";
    }

    @GetMapping("/Home/Lab")
    public String labHomePage(){
        return "/main/labHome";
    }

}
