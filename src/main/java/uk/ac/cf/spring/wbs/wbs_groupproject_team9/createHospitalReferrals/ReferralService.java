package uk.ac.cf.spring.wbs.wbs_groupproject_team9.createHospitalReferrals;

import java.util.List;

public interface ReferralService {

    void save(Referral referral);
    Referral getReferral(String hospital);
    List<Referral> getAllReferrals();
    void saveReferral(Referral referral);
    String generateCode();
}
