package uk.ac.cf.spring.wbs.wbs_groupproject_team9.hospitalDirectory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.jdbc.DataJdbcTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJdbcTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@TestPropertySource(properties = "spring.sql.init.mode=never")
class HdRepositoryTests {

    @Autowired
    private HdRepository hdRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setupDatabase() {
        jdbcTemplate.execute("DROP TABLE IF EXISTS \"hospitals\"");
        jdbcTemplate.execute("DROP TABLE IF EXISTS hospitals");

        jdbcTemplate.execute("""
            CREATE TABLE "hospitals" (
                id UUID PRIMARY KEY,
                name VARCHAR(150),
                reference_code VARCHAR(50)
            );
        """);
    }

    @Test
    void findAllAsDto_ShouldReturnCorrectData() {
        insertHospital("St. Mary's", "CODE-123");

        List<HdDTO> results = hdRepository.findAllAsDto();

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getName()).isEqualTo("St. Mary's");
        assertThat(results.get(0).getCode()).isEqualTo("CODE-123");
    }

    private void insertHospital(String name, String code) {
        jdbcTemplate.update(
                "INSERT INTO \"hospitals\" (id, name, reference_code) VALUES (?, ?, ?)",
                UUID.randomUUID(), name, code
        );
    }
}