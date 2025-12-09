package uk.ac.cf.spring.wbs.wbs_groupproject_team9.hospitalDirectory;

import org.junit.jupiter.api.BeforeEach; // Import this
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.TestPropertySource;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.hospitalDirectory.HdEntity;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@TestPropertySource(properties = "spring.sql.init.mode=never")
class HdRepositoryTests {

    @Autowired
    private HdRepository hdRepository;

    @BeforeEach
    void setUp() {
        hdRepository.deleteAll();
    }

    @Test
    void findAllAsDto_ShouldReturnCorrectData() {
        // 1. Arrange
        HdEntity hospital = new HdEntity();
        hospital.setId(UUID.randomUUID());
        hospital.setName("St. Mary's");
        hospital.setReferralCode("CODE-123");

        hdRepository.save(hospital);

        List<HdDTO> results = hdRepository.findAllAsDto();

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getName()).isEqualTo("St. Mary's");
        assertThat(results.get(0).getCode()).isEqualTo("CODE-123");
    }
}