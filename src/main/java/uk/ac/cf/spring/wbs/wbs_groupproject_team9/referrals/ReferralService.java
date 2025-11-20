package uk.ac.cf.spring.wbs.wbs_groupproject_team9.referrals;

public interface ReferralService {

    void save(Referral referral);
    Referral getReferral(String hospital);
    String generateCode(Referral referral);
}
