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

    // Delete staff member using their email
    public void removeStaffMember(String email) {
        String sql = "DELETE FROM users WHERE email = ?";
        jdbcTemplate.update(sql, email);
    }
}