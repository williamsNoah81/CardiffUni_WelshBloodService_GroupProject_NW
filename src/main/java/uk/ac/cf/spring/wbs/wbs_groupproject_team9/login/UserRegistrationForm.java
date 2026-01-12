package uk.ac.cf.spring.wbs.wbs_groupproject_team9.login;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserRegistrationForm {
    @NotEmpty(message = "First Name Required")
    private String firstName;

    @NotEmpty(message = "Last Name Required")
    private String lastName;

    @NotEmpty(message = "Email Required")
    // This mitigated XSS by making sure that this is the correct format
    // It also mitigates SQL Injection in the same way
    @Email(message = "Please provide a valid email address")
    private String email;

//  prevents a simple password, leading to mitigation of brute force attacks
    @Size(min = 8, message = "Password must be 8+ characters")
    private String password;

    @NotEmpty(message = "Select a Role")
    private String role;

    private String hospitalRefCode;


}
