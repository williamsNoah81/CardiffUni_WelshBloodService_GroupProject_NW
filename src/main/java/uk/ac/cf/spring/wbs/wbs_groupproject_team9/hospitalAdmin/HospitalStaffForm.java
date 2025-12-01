package uk.ac.cf.spring.wbs.wbs_groupproject_team9.hospitalAdmin;

import lombok.Data;

// All the data from the form, to create a new staff member
@Data
public class HospitalStaffForm {
    private String firstName;
    private String lastName;
    private String email;
    private String role;
    private String password;
}
