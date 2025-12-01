package uk.ac.cf.spring.wbs.wbs_groupproject_team9.hospitalAdmin;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.login.UserRepository;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class HospitalAdminServiceTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private HospitalAdminService hospitalAdminService;

    // Test that a staff member is added correctly
    @Test
    public void AddStaffMember() {
        String adminEmail = "admin@hospital.com";
        String hospitalCode = "REF123";
        HospitalStaffForm form = new HospitalStaffForm();
        form.setFirstName("testName");
        form.setLastName("testSurname");
        form.setEmail("test@hospital.com");
        form.setRole("HOSPITAL_USER");
        when(jdbcTemplate.queryForObject(anyString(), eq(String.class), eq(adminEmail)))
                .thenReturn(hospitalCode);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPass");
        hospitalAdminService.addStaffMember(form, adminEmail);
        verify(userRepository).registerUser(
                eq("testName"), eq("testSurname"), eq("test@hospital.com"),
                eq("encodedPass"), eq("HOSPITAL_USER"), eq(hospitalCode)
        );
    }

    // Test that a account cant be removed if it belongs to another hospital
    @Test
    public void PreventRemovingStaffFromDiffHospital() {
        String adminEmail = "test1@gmail.com";
        String targetEmail = "test2@gmail.com";
        String hospitalACode = "code1";
        when(jdbcTemplate.queryForObject(anyString(), eq(String.class), eq(adminEmail)))
                .thenReturn(hospitalACode);
        when(jdbcTemplate.update(anyString(), eq(targetEmail), eq(hospitalACode)))
                .thenReturn(0);
        assertThrows(SecurityException.class, () -> {
            hospitalAdminService.removeStaffMember(targetEmail, adminEmail);
        });
    }

    // Test taht the service loads staff for the admins hospital
    @Test
    public void ReturnStaffListForHospital() {
        String adminEmail = "test@hospital.com";
        String hospitalCode = "REF123";

        when(jdbcTemplate.queryForObject(anyString(), eq(String.class), eq(adminEmail)))
                .thenReturn(hospitalCode);
        hospitalAdminService.getStaffForHospitalAdmin(adminEmail);
        verify(jdbcTemplate).query(contains("WHERE u.reference_code = ?"), any(RowMapper.class), eq(hospitalCode));
    }
}