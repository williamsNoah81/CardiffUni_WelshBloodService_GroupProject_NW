package uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewAllReferrals;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.createHospitalReferrals.Referral;

import java.util.List;

@Repository
public class ViewAllRepositoryImpl implements ViewAllRepository {
    private final JdbcTemplate jdbc;
    private RowMapper<ViewAllDTO> rowMapper;

    public ViewAllRepositoryImpl(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
        setRowMapper();
    }

    public void setRowMapper() {
        rowMapper = (rs, i) -> new ViewAllDTO(
                rs.getString("questionnaireName"),
                rs.getString("categoryName"),
                rs.getString("outcomeCode"),
                rs.getTimestamp("createdAt"),
                rs.getString("hospitalName")
        );
    }
    public List<ViewAllDTO> getListOfReferrals() {
        String sql = "SELECT q.name, c.name, r.outcome_code, r.created_at) (" +
                "        FROM reference_results r" +
                "        JOIN r.questionnaire q" +
                "        JOIN q.category c" +
                "        WHERE r.referencer = :userId";
        return jdbc.query(sql, rowMapper);
    }
}
