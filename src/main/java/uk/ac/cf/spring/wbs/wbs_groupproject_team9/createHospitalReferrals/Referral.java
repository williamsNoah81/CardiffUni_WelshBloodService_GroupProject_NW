package uk.ac.cf.spring.wbs.wbs_groupproject_team9.createHospitalReferrals;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class Referral {
    @NotEmpty(message = "{validation.message.hospital.name}")
    private String Hospital;
    private String Code;

public Referral(String Hospital) {
    this.Hospital = Hospital;
    this.Code = "";
}

public Referral() {
    this.Hospital = "";
    this.Code = "";
}

}
