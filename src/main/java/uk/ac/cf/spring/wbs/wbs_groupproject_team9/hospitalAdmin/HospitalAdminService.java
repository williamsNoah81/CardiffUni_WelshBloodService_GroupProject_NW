package uk.ac.cf.spring.wbs.wbs_groupproject_team9.hospitalAdmin;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.List;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.login.UserRepository;
import java.util.UUID;

@Service
public class HospitalAdminService {

    private final JdbcTemplate jdbcTemplate;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public HospitalAdminService(JdbcTemplate jdbcTemplate, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.jdbcTemplate = jdbcTemplate;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Retrieve all staff for the hospital
    public List<HospitalStaffDTO> getStaffForHospitalAdmin(String adminEmail) {
        // Get the reference code for the hospital admin
        String getCodeSql = "SELECT reference_code FROM users WHERE email = ?";
        String hospitalCode = jdbcTemplate.queryForObject(getCodeSql, String.class, adminEmail);

        // Retrieve all staff members with the same reference code
        String getStaffSql = """
            SELECT u.id, u.first_name, u.last_name, u.email, r.name as role_name
            FROM users u
            JOIN roles r ON u.role_id = r.id
            WHERE u.reference_code = ?
        """;

        return jdbcTemplate.query(getStaffSql, (rs, rowNum) -> new HospitalStaffDTO(
                rs.getString("id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("email"),
                rs.getString("role_name")
        ), hospitalCode);
    }

    // For adding staff members to the hospital
    public String addStaffMember(HospitalStaffForm form, String adminEmail) {
        // Get the hospital's reference code
        String getCodeSql = "SELECT reference_code FROM users WHERE email = ?";
        String hospitalCode = jdbcTemplate.queryForObject(getCodeSql, String.class, adminEmail);

        //Generate password and encode it
        String generatedPassword = UUID.randomUUID().toString().substring(0, 8);
        String encodedPassword = passwordEncoder.encode(generatedPassword);

        // Save the new users data
        userRepository.registerUser(
                form.getFirstName(),
                form.getLastName(),
                form.getEmail(),
                encodedPassword,
                form.getRole(),
                hospitalCode
        );
        return generatedPassword;
    }

    // Gte user ID by using their email
    public String getUserIdByEmail(String email) {
        String sql = "SELECT id FROM users WHERE email = ?";
        try {
            return jdbcTemplate.queryForObject(sql, String.class, email);
        } catch (Exception e) {
            return null;
        }
    }
    // For updating a users details
    public String updateStaffMember(String id, String firstName, String lastName, String email, boolean resetPassword, String adminEmail) {

        // Get admins hospital reference code
        String getCodeSql = "SELECT reference_code FROM users WHERE email = ?";
        String adminRefCode = jdbcTemplate.queryForObject(getCodeSql, String.class, adminEmail);

        String sql;
        int rows;

        if (resetPassword) {
            String newPass = java.util.UUID.randomUUID().toString().substring(0, 8);
            String encoded = passwordEncoder.encode(newPass);

            sql = "UPDATE users SET first_name=?, last_name=?, email=?, password=? WHERE id=? AND reference_code=?";
            rows = jdbcTemplate.update(sql, firstName, lastName, email, encoded, id, adminRefCode);

            if (rows == 0) throw new SecurityException("Access Denied or User Not Found");
            return newPass;
        } else {
            sql = "UPDATE users SET first_name=?, last_name=?, email=? WHERE id=? AND reference_code=?";
            rows = jdbcTemplate.update(sql, firstName, lastName, email, id, adminRefCode);

            if (rows == 0) throw new SecurityException("Access Denied or User Not Found");
            return null;
        }
    }

    // Delete staff member using their email
    public void removeStaffMember(String targetEmail, String currentAdminEmail) {
        // Get the admins reference code
        String getCodeSql = "SELECT reference_code FROM users WHERE email = ?";
        String adminRefCode = jdbcTemplate.queryForObject(getCodeSql, String.class, currentAdminEmail);

        // Delete the user only if they have the same reference code
        String sql = "DELETE FROM users WHERE email = ? AND reference_code = ?";
        int rows = jdbcTemplate.update(sql, targetEmail, adminRefCode);

        if (rows == 0) {
            throw new SecurityException("Access Denied: User does not belong to your hospital.");
        }
    }
}