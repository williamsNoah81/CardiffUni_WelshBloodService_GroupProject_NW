package uk.ac.cf.spring.wbs.wbs_groupproject_team9.hospitalAdmin;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

// All the data from the form, to create a new staff member
@Data
public class HospitalStaffForm {
    @NotEmpty(message = "A first name is required")
    private String firstName;

    @NotEmpty(message = "A last name is required")
    private String lastName;

    @Email(message = "Invalid email")
    @NotEmpty(message = "Email is required")
    private String email;

    @NotEmpty(message = "The user must have a role")
    private String role;

    private String password;
}
