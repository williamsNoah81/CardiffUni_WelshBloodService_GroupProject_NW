package uk.ac.cf.spring.wbs.wbs_groupproject_team9.createHospitalReferrals;


import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;


import java.util.List;
import java.util.UUID;

@Repository
public class ReferralRepositoryImpl implements ReferralRepository {

    private Referral referral;
    private final JdbcTemplate jdbc;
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

    // All functions use JDBC prepared statements
    // which treat inputs as data, preventing SQL Injection
    public void update(Referral referral) {
        String sql = "update hospitals set reference_code = ? where name = ?";
        jdbc.update(sql, referral.getCode(), referral.getHospital());
    }

    public void saveNew(Referral referral) {
        //This is a prepared statement, therefore will prevent SQL injection,
        //due to the input not being treated as code, and instead as data
       String sql = "insert into hospitals(id, name, reference_code) values (uuid(), ?, ?)";
       jdbc.update(sql, referral.getHospital(), referral.getCode());
    }

    public Referral getReferral(String hospital) {
        String sql = "select * from hospitals where name = ?";
        return jdbc.queryForObject(sql, rowMapper, hospital);
    }

    public List<Referral> getAllReferrals() {
        String sql = "select name, reference_code from hospitals";
        return jdbc.query(sql, rowMapper);
    }

    public Boolean isUnique(String code) {
        //finds any records with the same code as the new code
        //it returns whether any were found
        String sql = "select name, reference_code from hospitals where reference_code = ?";
        int rows = jdbc.query(sql,rowMapper,code).size();
        boolean result = rows == 0;
        return result;
    }

    public Boolean isNew(Referral referral) {
        //finds any records with the same name as the new hospital
        //it returns whether any were found
        String hospitalName = referral.getHospital();
        String sql = "select name, reference_code from hospitals where name = ?";
        int rows = jdbc.query(sql,rowMapper,hospitalName).size();
        return rows == 0;
    }
}
