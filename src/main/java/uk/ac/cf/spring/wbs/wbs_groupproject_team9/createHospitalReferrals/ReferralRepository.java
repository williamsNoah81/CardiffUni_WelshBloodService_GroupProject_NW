package uk.ac.cf.spring.wbs.wbs_groupproject_team9.createHospitalReferrals;

import java.util.List;

public interface ReferralRepository {

    void saveNew(Referral referral);
    void update(Referral referral);
    Referral getReferral(String hospital);
    List<Referral> getAllReferrals();
    Boolean isUnique(String code);
    Boolean isNew(Referral referral);
}
