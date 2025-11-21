package uk.ac.cf.spring.wbs.wbs_groupproject_team9.referrals;

import org.springframework.stereotype.Repository;

@Repository
public class ReferralRepositoryImpl implements ReferralRepository {
    public void save(Referral referral) {

    }

    public Referral getReferral(String hospital) {
        return null;
    }

    public Boolean isUnique(String code) {
        //temporarily returns true
        return true;
    }
}
