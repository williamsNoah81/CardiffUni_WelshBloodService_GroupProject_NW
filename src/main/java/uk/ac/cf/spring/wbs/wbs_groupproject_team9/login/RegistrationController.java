package uk.ac.cf.spring.wbs.wbs_groupproject_team9.login;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class RegistrationController {
    private final RegistrationService registrationService;
    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @GetMapping("/signup")
    public String showSignup(Model model) {
        model.addAttribute("registrationForm", new UserRegistrationForm());
        return "login/signup";
    }

    @PostMapping("/signup")
    public String processSignup(@Valid @ModelAttribute("registrationForm") UserRegistrationForm form,
                                BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "login/signup";
        }
        try {
            registrationService.register(form);
        } catch (Exception e) {
            return "login/signup";
        }
        return "redirect:/login";
    }
}
