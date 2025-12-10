package uk.ac.cf.spring.wbs.wbs_groupproject_team9.login;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String showLoginForm() {
        return "login/login";
    }

    @GetMapping("/home/redirect")
    public String redirectBasedOnRole(Authentication auth) {
        if (auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_LAB_WORKER"))) {
            return "redirect:/home/lab";
        }
        else if (auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_HOSPITAL_ADMIN"))) {
            return "redirect:/home/hospital";
        }
        else if (auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_HOSPITAL_USER"))) {
            return "redirect:/home/hospital";
        }
        return "redirect:/login";
    }

}
