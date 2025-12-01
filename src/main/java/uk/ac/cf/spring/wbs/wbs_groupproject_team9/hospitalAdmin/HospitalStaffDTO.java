package uk.ac.cf.spring.wbs.wbs_groupproject_team9.hospitalAdmin;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class HospitalStaffDTO {
    // All the data we need to show for each staff member
    private String id;
    private String firstName;
    private String lastName;
    private String email;
    private String role;
}