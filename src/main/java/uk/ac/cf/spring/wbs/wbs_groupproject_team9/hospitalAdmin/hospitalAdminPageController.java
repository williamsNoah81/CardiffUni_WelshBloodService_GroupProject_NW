package uk.ac.cf.spring.wbs.wbs_groupproject_team9.hospitalAdmin;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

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
    public String addStaffMember(@ModelAttribute HospitalStaffForm staffForm, Principal principal) {
        String currentUserEmail = principal.getName();

        // Use service to save the new staff member
        hospitalAdminService.addStaffMember(staffForm, currentUserEmail);

        // Redirect to refresh the list
        return "redirect:/hospital-admin";
    }
}