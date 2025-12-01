package uk.ac.cf.spring.wbs.wbs_groupproject_team9.hospitalAdmin;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.security.Principal;
import java.util.List;

@Controller
public class hospitalAdminPageController {

    private final HospitalAdminService hospitalAdminService;

    public hospitalAdminPageController(HospitalAdminService hospitalAdminService) {
        this.hospitalAdminService = hospitalAdminService;
    }

    // For displauying the hospital admin page
    @GetMapping("/hospital-admin")
    public String showHospitalAdmin(Model model, Principal principal) {
        // Get the email of hospital admin
        String currentUserEmail = principal.getName();

        // Get the staff list for their hospital
        List<HospitalStaffDTO> staffList = hospitalAdminService.getStaffForHospitalAdmin(currentUserEmail);

        // Add to model so Thymeleaf can use it
        model.addAttribute("staffList", staffList);
        return "hospitalAdmin/hospitalAdmin";
    }

    // For adding a new staff member to the hospital
    @PostMapping("/hospital-admin/add")
    public String addStaffMember(@ModelAttribute HospitalStaffForm staffForm, Principal principal, RedirectAttributes redirectAttributes) {
        String currentUserEmail = principal.getName();

        // Store the new users password
        String rawPassword = hospitalAdminService.addStaffMember(staffForm, currentUserEmail);

        // Use service to save the new staff member and send the user data to the frontend
        redirectAttributes.addFlashAttribute("createdEmail", staffForm.getEmail());
        redirectAttributes.addFlashAttribute("createdPassword", rawPassword);
        redirectAttributes.addFlashAttribute("createdUser", staffForm.getFirstName() + " " + staffForm.getLastName());


        // Redirect to refresh the list
        return "redirect:/hospital-admin";
    }

    // Endpoint for deleting staff members using their email
    @PostMapping("/hospital-admin/delete")
    public String deleteStaffMember(@RequestParam("email") String email) {
        hospitalAdminService.removeStaffMember(email);
        return "redirect:/hospital-admin";
    }
}