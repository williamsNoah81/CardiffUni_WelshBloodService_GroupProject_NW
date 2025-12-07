package uk.ac.cf.spring.wbs.wbs_groupproject_team9.hospitalDirectory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@TestPropertySource(properties = "spring.sql.init.mode=never")
@Transactional
public class HdFullTest {

    @Autowired
    HdRepository hdRepository;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void setupDatabase() {
        jdbcTemplate.execute("DROP TABLE IF EXISTS \"hospitals\"");
        jdbcTemplate.execute("""
            CREATE TABLE "hospitals" (
                id UUID PRIMARY KEY,
                name VARCHAR(150),
                reference_code VARCHAR(50)
            );
        """);
    }

    @Test
    @WithMockUser(username = "adminTest", roles = "LAB_WORKER")
    void DisplaysHospitalsFromDataBase() throws Exception {

        insertHospital("Hospital", "CODE12");

        List<HdDTO> hospitals = hdRepository.findAllAsDto();

        mvc.perform(get("/lab/hospitalDirectory"))
                .andExpect(status().isOk())
                .andExpect(view().name("/hospitalDirectory/hospitalDirectory"))
                .andExpect( model().attributeExists("hospitals") )
                .andExpect( model().attribute("hospitals", hospitals)
                );

    }

    private void insertHospital(String name, String code) {
        // 2. INSERT
        // Table: "hospitals" (Quoted)
        // Columns: Unquoted to match the CREATE statement above
        jdbcTemplate.update(
                "INSERT INTO \"hospitals\" (id, name, reference_code) VALUES (?, ?, ?)",
                UUID.randomUUID(), name, code
        );
    }

}
