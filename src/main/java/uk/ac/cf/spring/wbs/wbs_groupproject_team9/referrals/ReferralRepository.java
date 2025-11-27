package uk.ac.cf.spring.wbs.wbs_groupproject_team9.referrals;

import java.util.List;

public interface ReferralRepository {

    void save(Referral referral);
    Referral getReferral(String hospital);
    List<Referral> getAllReferrals();
    Boolean isUnique(String code);
}
