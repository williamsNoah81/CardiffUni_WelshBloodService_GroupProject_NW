package uk.ac.cf.spring.wbs.wbs_groupproject_team9.referrals;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ReferralForm {
    private String Hospital;
    private String Code;

    public ReferralForm(String Hospital) {
        this.Hospital = Hospital;
        this.Code = "";
    }
}
