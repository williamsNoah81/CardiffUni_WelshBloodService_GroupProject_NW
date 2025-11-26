package uk.ac.cf.spring.wbs.wbs_groupproject_team9.mainMenu;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Controller
@RequestMapping("/home")
public class HomeController {

    @GetMapping("/hospital")
    public String hospitalHomePage(){
        return "/main/hospitalHome";
    }

    @GetMapping("/lab")
    public String labHomePage(){
        return "/main/labHome";
    }

}
