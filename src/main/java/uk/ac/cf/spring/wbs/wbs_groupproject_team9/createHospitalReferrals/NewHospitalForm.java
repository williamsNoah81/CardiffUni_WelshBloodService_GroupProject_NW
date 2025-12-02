package uk.ac.cf.spring.wbs.wbs_groupproject_team9.createHospitalReferrals;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class NewHospitalForm {
    @NotEmpty(message = "")
    private String HospitalName;
}
