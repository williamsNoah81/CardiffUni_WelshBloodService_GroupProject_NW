package uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/**
 * Helper to get the current hospital's reference_code
 * from the logged-in user (via users table).
 *
 * Login uses email as username (JdbcUserDetailsManager on users.email),
 * so we read email from SecurityContext and query users.reference_code.
 */
@Service
public class CurrentHospitalService {

    private final JdbcTemplate jdbcTemplate;

    public CurrentHospitalService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * @return hospital reference_code for the current user
     * @throws IllegalStateException if no authenticated user
     *                               or user has no reference_code
     */
    public String getCurrentHospitalReferenceCode() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()
                || "anonymousUser".equals(auth.getPrincipal())) {
            throw new IllegalStateException("No authenticated user in security context.");
        }

        // Username == email because of your SecurityConfig
        String email = auth.getName();

        String sql = "SELECT reference_code FROM users WHERE email = ?";

        try {
            String refCode = jdbcTemplate.queryForObject(sql, String.class, email);

            if (refCode == null || refCode.isBlank()) {
                // LAB users will have NULL reference_code; they should not use questionnaire flow
                throw new IllegalStateException("Current user has no hospital reference_code.");
            }

            return refCode;
        } catch (EmptyResultDataAccessException ex) {
            throw new IllegalStateException("No user found for email: " + email, ex);
        }
    }
}
