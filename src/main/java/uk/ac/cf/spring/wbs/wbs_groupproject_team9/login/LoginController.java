package uk.ac.cf.spring.wbs.wbs_groupproject_team9.login;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String showLoginForm() {
        return "login/login";
    }

    @GetMapping("/labHome")
    @ResponseBody
    public String labHome() {
        return "/labHome";
    }

    @GetMapping("/hospitalHome")
    @ResponseBody
    public String hospitalHome() {
        return "/hospitalHome";
    }
}
