package uk.ac.cf.spring.wbs.wbs_groupproject_team9.referrals;

public interface ReferralRepository {

    void save(Referral referral);
    Referral getReferral(String hospital);
    Boolean isUnique(String code);
}
