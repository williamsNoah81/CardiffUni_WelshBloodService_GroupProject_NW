package uk.ac.cf.spring.wbs.wbs_groupproject_team9.hospitalAdmin;

import jakarta.validation.Valid;
import org.slf4j.Logger; // Import Logger
import org.slf4j.LoggerFactory; // Import LoggerFactory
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

    // Start logger
    private static final Logger logger = LoggerFactory.getLogger(hospitalAdminPageController.class);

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

        // Add empty forms for creating and editing
        if (!model.containsAttribute("staffForm")) {
            model.addAttribute("staffForm", new HospitalStaffForm());
        }
        if (!model.containsAttribute("editForm")) {
            model.addAttribute("editForm", new HospitalStaffEditForm());
        }

        return "hospitalAdmin/hospitalAdmin";
    }

    // For adding a new staff member to the hospital
    @PostMapping("/hospital-admin/add")
    public String addStaffMember(@Valid @ModelAttribute("staffForm") HospitalStaffForm staffForm,
                                 BindingResult bindingResult,
                                 Principal principal,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {

        String currentUserEmail = principal.getName();
        logger.info("AUDIT: Admin '{}' is attempting to add new staff member '{}'", currentUserEmail, staffForm.getEmail());

        // If there are any errors, return to the page
        if (bindingResult.hasErrors()) {
            // Reload the list so the table doesn't disappear
            List<HospitalStaffDTO> staffList = hospitalAdminService.getStaffForHospitalAdmin(currentUserEmail);
            model.addAttribute("staffList", staffList);
            // Ensure edit form is also present
            model.addAttribute("editForm", new HospitalStaffEditForm());
            return "hospitalAdmin/hospitalAdmin";
        }

        try {
            // Store the new users password
            String rawPassword = hospitalAdminService.addStaffMember(staffForm, currentUserEmail);

            // Use service to save the new staff member and send the user data to the frontend
            redirectAttributes.addFlashAttribute("createdEmail", staffForm.getEmail());
            redirectAttributes.addFlashAttribute("createdPassword", rawPassword);
            redirectAttributes.addFlashAttribute("createdUser", staffForm.getFirstName() + " " + staffForm.getLastName());
            logger.info("AUDIT: Admin '{}' successfully added staff member '{}'", currentUserEmail, staffForm.getEmail());

            // Catch errors like duplicate emails
        } catch (Exception e) {
            // Catches any other unexpected errors
            logger.error("Admin '{}' failed to add '{}'. Error: {}", currentUserEmail, staffForm.getEmail(), e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage", "An unexpected error occurred. Please try again.");
            return "redirect:/hospital-admin";
        }

        // Redirect to refresh the list
        return "redirect:/hospital-admin";
    }

    // For updating a hospital users data
    @PostMapping("/hospital-admin/edit")
    public String editStaffMember(
            @Valid @ModelAttribute("editForm") HospitalStaffEditForm editForm,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            Model model,
            Principal principal) {

        String currentUserEmail = principal.getName();
        logger.info("AUDIT: Admin '{}' is attempting to edit staff member '{}'", currentUserEmail, editForm.getEmail());

        if (bindingResult.hasErrors()) {
            // Reload the staff list so the background table isn't empty
            List<HospitalStaffDTO> staffList = hospitalAdminService.getStaffForHospitalAdmin(currentUserEmail);
            model.addAttribute("staffList", staffList);
            model.addAttribute("staffForm", new HospitalStaffForm());
            model.addAttribute("showEditModal", true);

            return "hospitalAdmin/hospitalAdmin";
        }

        try {
            String currentUserId = hospitalAdminService.getUserIdByEmail(currentUserEmail);

            // Update the staff details
            String newPassword = hospitalAdminService.updateStaffMember(
                    editForm.getId(),
                    editForm.getFirstName(),
                    editForm.getLastName(),
                    editForm.getEmail(),
                    editForm.isResetPassword(),
                    currentUserEmail);

            // If the user is chaning their own password
            if (editForm.getId().equals(currentUserId) && !editForm.getEmail().equals(currentUserEmail)) {
                Authentication oldAuth = SecurityContextHolder.getContext().getAuthentication();
                Authentication newAuth = new UsernamePasswordAuthenticationToken(
                        editForm.getEmail(),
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

            redirectAttributes.addFlashAttribute("createdUser", editForm.getFirstName() + " " + editForm.getLastName());
            redirectAttributes.addFlashAttribute("createdEmail", editForm.getEmail());

            if (newPassword == null) {
                redirectAttributes.addFlashAttribute("successMessage", "Details updated successfully.");
            }

            logger.info("AUDIT: Admin '{}' successfully updated staff member '{}'. Password Reset: {}", currentUserEmail, editForm.getEmail(), editForm.isResetPassword());

        } catch (Exception e) {
            logger.error("Admin '{}' failed to update staff '{}'. Error: {}", currentUserEmail, editForm.getEmail(), e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage", "Error updating staff: " + e.getMessage());
        }

        return "redirect:/hospital-admin";
    }

    // Endpoint for deleting staff members using their email
    @PostMapping("/hospital-admin/delete")
    public String deleteStaffMember(@RequestParam("email") String email, Principal principal) {
        String adminEmail = principal.getName();
        logger.info("AUDIT: Admin '{}' is deleting staff member '{}'", adminEmail, email);

        try {
            hospitalAdminService.removeStaffMember(email, adminEmail);
            logger.info("AUDIT: Admin '{}' successfully deleted staff member '{}'", adminEmail, email);
        } catch (Exception e) {
            logger.error("Admin '{}' failed to delete staff '{}'. Error: {}", adminEmail, email, e.getMessage(), e);
        }

        return "redirect:/hospital-admin";
    }
}
