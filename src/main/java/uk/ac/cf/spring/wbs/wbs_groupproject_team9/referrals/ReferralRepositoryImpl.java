package uk.ac.cf.spring.wbs.wbs_groupproject_team9.referrals;


import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Repository
public class ReferralRepositoryImpl implements ReferralRepository {

    private JdbcTemplate jdbc;
    private RowMapper<Referral> rowMapper;

    public ReferralRepositoryImpl(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
        setRowMapper();
    }

    public void setRowMapper() {
        rowMapper = (rs, i) -> new Referral(
                rs.getString("name"),
                rs.getString("reference_code")
        );
    }

    public void save(Referral referral) {
        String sql = "update hospitals set reference_code = ? where name = ?";
        jdbc.update(sql, referral.getCode(), referral.getHospital());
    }

    public Referral getReferral(String hospital) {
        String sql = "select * from hospitals where name = ?";
        return jdbc.queryForObject(sql, rowMapper, hospital);
//        return new Referral("hospital", "abcdef");
    }

    public List<Referral> getAllReferrals() {
        String sql = "select name, reference_code from hospitals";
        return jdbc.query(sql, rowMapper);
//        return List.of(new Referral("Hospital A"),
//                new Referral("Hospital B"));
    }

    public Boolean isUnique(String code) {
        //temporarily returns true
        String sql = "select count(1) from hospitals where reference_code = ?";
        boolean result = jdbc.query(sql,rowMapper,code).isEmpty();
        System.out.println(result);
        return result;
//        return true;
    }
}
