package uk.ac.cf.spring.wbs.wbs_groupproject_team9.referrals;

import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ReferralRepositoryImpl implements ReferralRepository {

    private JdbcTemplate jdbc;
    private RowMapper<Referral> rowMapper;

    public void save(Referral referral) {

    }

    public Referral getReferral(String hospital) {
        return (new  Referral("HospitalA"));
    }

    public List<Referral> getAllReferrals() {
        return List.of(new  Referral("HospitalA"),
                new Referral("HospitalB"));
    }

    public Boolean isUnique(String code) {
        //temporarily returns true
        return true;
    }
}
