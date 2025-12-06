package uk.ac.cf.spring.wbs.wbs_groupproject_team9.hospitalAdmin;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.UUID;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
public class HospitalAdminRepositoryTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // pass, retrieve reference code for hospital admin
//    @Test
//    void retrieveReferenceCode() {
//        // Insert a fake hospital with reference code
//        String userId = UUID.randomUUID().toString();
//        String hospitalId = UUID.randomUUID().toString();
//        String refCode = "REF123";
//
//        // Run the query
//        String insertHospitalSql = String.format(
//                "INSERT INTO hospitals (id, name, reference_code) VALUES ('%s', 'Test Hospital', '%s')",
//                hospitalId, refCode
//        );
//        jdbcTemplate.execute(insertHospitalSql);
//
//        String insertUserSql = String.format(
//                "INSERT INTO users (id, first_name, last_name, email, reference_code, password, role_id) " +
//                        "VALUES ('%s', 'Test', 'Admin', 'admin@test.com', '%s', 'password123', 1)",
//                userId, refCode
//        );
//        jdbcTemplate.execute(insertUserSql);
//
//        String selectSql = "SELECT reference_code FROM users WHERE email = ?";
//        String result = jdbcTemplate.queryForObject(selectSql, String.class, "admin@test.com");
//
//        assertThat(result).isEqualTo(refCode);
//    }
}