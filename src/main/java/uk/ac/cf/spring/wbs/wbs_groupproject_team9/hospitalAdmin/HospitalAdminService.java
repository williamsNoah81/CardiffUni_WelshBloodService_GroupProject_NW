package uk.ac.cf.spring.wbs.wbs_groupproject_team9.hospitalAdmin;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HospitalAdminService {

    private final JdbcTemplate jdbcTemplate;

    public HospitalAdminService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<HospitalStaffDTO> getStaffForHospitalAdmin(String adminEmail) {
        // Get the reference code for the hospital admin
        String getCodeSql = "SELECT reference_code FROM users WHERE email = ?";
        String hospitalCode = jdbcTemplate.queryForObject(getCodeSql, String.class, adminEmail);

        // Retrieve all staff members with the same reference code
        String getStaffSql = """
            SELECT first_name, last_name, email, r.name as role_name
            FROM users u
            JOIN roles r ON u.role_id = r.id
            WHERE u.reference_code = ?
        """;

        return jdbcTemplate.query(getStaffSql, (rs, rowNum) -> new HospitalStaffDTO(
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("email"),
                rs.getString("role_name")
        ), hospitalCode);
    }
}