package uk.ac.cf.spring.wbs.wbs_groupproject_team9.hospitalAdmin;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class HospitalStaffEditForm {
    @NotEmpty(message = "ID is required")
    private String id;

    @NotEmpty(message = "First name is required")
    @Size(min = 3, max = 50, message = "First name must be between 3 and 50 characters")
    private String firstName;

    @NotEmpty(message = "Last name is required")
    @Size(min = 3, max = 50, message = "Last name must be between 3 and 50 characters")
    private String lastName;

    // This mitigated XSS by making sure that this is the correct format
    // which includes the lack of <> before the @
    @Email(message = "Invalid email format")
    @NotEmpty(message = "Email is required")
    private String email;

    private boolean resetPassword;
}