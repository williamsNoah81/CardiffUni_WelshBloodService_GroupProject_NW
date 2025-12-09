package uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewAllReferrals;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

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
        String sql = "SELECT q.name, c.name, r.outcome_code, r.created_at, h.name " +
                "        FROM reference_results r" +
                "        JOIN questionnaire q" +
                "        JOIN categories c" +
                "        JOIN hospitals h" +
                "        WHERE r.is_educational = false" +
                "        ORDER BY h.name";
        return jdbc.query(sql, rowMapper);
    }
}
