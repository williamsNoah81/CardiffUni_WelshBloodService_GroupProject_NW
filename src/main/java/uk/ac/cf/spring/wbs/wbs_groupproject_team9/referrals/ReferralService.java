package uk.ac.cf.spring.wbs.wbs_groupproject_team9.referrals;

import java.util.List;

public interface ReferralService {

    void save(Referral referral);
    Referral getReferral(String hospital);
    List<Referral> getAllReferrals();
    String generateCode(Referral referral);
}
