package uk.ac.cf.spring.wbs.wbs_groupproject_team9.referrals;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.util.Random;

@Data
@AllArgsConstructor
public class Referral {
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
