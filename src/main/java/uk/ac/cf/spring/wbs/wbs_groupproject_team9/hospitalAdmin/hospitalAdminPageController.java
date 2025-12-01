package uk.ac.cf.spring.wbs.wbs_groupproject_team9.hospitalAdmin;

import jakarta.validation.Valid;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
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
        model.addAttribute("staffList", staffList);
        model.addAttribute("staffForm", new HospitalStaffForm());

        return "hospitalAdmin/hospitalAdmin";
    }

    // For adding a new staff member to the hospital
    @PostMapping("/hospital-admin/add")
    public String addStaffMember(@Valid @ModelAttribute HospitalStaffForm staffForm, Principal principal, RedirectAttributes redirectAttributes, BindingResult bindingResult) {
        // If there are any errors, return to the page
        if (bindingResult.hasErrors()) {
            return "hospitalAdmin/hospitalAdmin";
        }
        try {
            String currentUserEmail = principal.getName();

            // Store the new users password
            String rawPassword = hospitalAdminService.addStaffMember(staffForm, currentUserEmail);

            // Use service to save the new staff member and send the user data to the frontend
            redirectAttributes.addFlashAttribute("createdEmail", staffForm.getEmail());
            redirectAttributes.addFlashAttribute("createdPassword", rawPassword);
            redirectAttributes.addFlashAttribute("createdUser", staffForm.getFirstName() + " " + staffForm.getLastName());

            // Catch errors like duplicate emails
        } catch (Exception e) {
            // Catches any other unexpected errors
            redirectAttributes.addFlashAttribute("errorMessage", "An unexpected error occurred. Please try again.");
            return "redirect:/hospital-admin";
        }
        // Redirect to refresh the list
        return "redirect:/hospital-admin";
    }

    // For updating a hospital users data
    @PostMapping("/hospital-admin/edit")
    public String editStaffMember(
            @RequestParam("id") String id,
            @RequestParam("firstName") String firstName,
            @RequestParam("lastName") String lastName,
            @RequestParam("email") String email,
            @RequestParam(value = "resetPassword", required = false) boolean resetPassword,
            RedirectAttributes redirectAttributes,
            Principal principal) {

        // Retrieve the hospital admins name and email
        String currentEmail = principal.getName();
        String currentUserId = hospitalAdminService.getUserIdByEmail(currentEmail);

        // Update the staff details
        String newPassword = hospitalAdminService.updateStaffMember(
                id, firstName, lastName, email, resetPassword, principal.getName());

        // If the user is chaning their own password
        if (id.equals(currentUserId) && !email.equals(currentEmail)) {
            Authentication oldAuth = SecurityContextHolder.getContext().getAuthentication();
            Authentication newAuth = new UsernamePasswordAuthenticationToken(
                    email,
                    oldAuth.getCredentials(),
                    oldAuth.getAuthorities()
            );
            SecurityContextHolder.getContext().setAuthentication(newAuth);
        }

        // Send the updated data to the frontend
        if (newPassword != null) {
            redirectAttributes.addFlashAttribute("alertTitle", "Staff Member Updated & Password Reset!");
            redirectAttributes.addFlashAttribute("createdPassword", newPassword);
        } else {
            redirectAttributes.addFlashAttribute("alertTitle", "Staff Member Updated!");
        }

        redirectAttributes.addFlashAttribute("createdUser", firstName + " " + lastName);
        redirectAttributes.addFlashAttribute("createdEmail", email);

        if (newPassword == null) {
            redirectAttributes.addFlashAttribute("successMessage", "Details updated successfully.");
        }

        return "redirect:/hospital-admin";
    }

    // Endpoint for deleting staff members using their email
    @PostMapping("/hospital-admin/delete")
    public String deleteStaffMember(@RequestParam("email") String email, Principal principal) {
        hospitalAdminService.removeStaffMember(email, principal.getName());
        return "redirect:/hospital-admin";
    }
}
