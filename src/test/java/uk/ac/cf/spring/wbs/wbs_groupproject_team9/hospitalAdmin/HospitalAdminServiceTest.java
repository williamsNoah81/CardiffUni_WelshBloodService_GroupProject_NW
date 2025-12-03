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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.AdditionalMatchers.not;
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

    // Pass, loads staff list for hospital
    @Test
    public void ReturnStaffListForHospital() {
        String adminEmail = "test@hospital.com";
        String hospitalCode = "REF123";

        when(jdbcTemplate.queryForObject(anyString(), eq(String.class), eq(adminEmail)))
                .thenReturn(hospitalCode);
        hospitalAdminService.getStaffForHospitalAdmin(adminEmail);
        verify(jdbcTemplate).query(contains("WHERE u.reference_code = ?"), any(RowMapper.class), eq(hospitalCode));
    }

    // Pass, staff member is saved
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

    // Pass, update without new password
    @Test
    public void UpdateStaffWithSamePassword() {
        String adminEmail = "admin@wbs.wales";
        String userId = "101";
        String hospitalReferenceCode = "REF123";

        // Mock lookup of admin's hospital reference
        when(jdbcTemplate.queryForObject(anyString(), eq(String.class), eq(adminEmail)))
                .thenReturn(hospitalReferenceCode);

        // Mock update where password is NOT being changed
        when(jdbcTemplate.update(not(contains("password=?")), any(), any(), any(), any(), any()))
                .thenReturn(1);
        String result = hospitalAdminService.updateStaffMember(userId, "First", "Last", "email@wbs.wales", false, adminEmail
        );
        assertNull(result);
    }

    // Pass, updating staff member with new password
    @Test
    public void UpdateStaffNewPassword() {
        String adminEmail = "admin@wbs.wales";
        String userId = "101";
        String hospitalReferenceCode = "REF123";

        // Mock lookup of the admin's hospital reference
        when(jdbcTemplate.queryForObject(anyString(), eq(String.class), eq(adminEmail)))
                .thenReturn(hospitalReferenceCode);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPass");
        when(jdbcTemplate.update(contains("password=?"), any(), any(), any(), any(), any(), any()))
                .thenReturn(1);

        // Call update with password reset enabled
        String generatedPassword = hospitalAdminService.updateStaffMember(userId, "First", "Last", "email@wbs.wales", true, adminEmail
        );
        assertNotNull(generatedPassword);

        // Verify the update worked
        verify(jdbcTemplate).update(contains("UPDATE users SET"), any(), any(), any(), eq("encodedPass"), eq(userId), eq(hospitalReferenceCode)
        );
    }

    // Pass, staff removed successfully
    @Test
    public void RemoveStaff() {
        String adminEmail = "admin@wbs.wales";
        String staffEmail = "staff@wbs.wales";
        String hospitalReferenceCode = "REF123";
        when(jdbcTemplate.queryForObject(anyString(), eq(String.class), eq(adminEmail)))
                .thenReturn(hospitalReferenceCode);
        when(jdbcTemplate.update(anyString(), eq(staffEmail), eq(hospitalReferenceCode)))
                .thenReturn(1);
        hospitalAdminService.removeStaffMember(staffEmail, adminEmail);
    }

    // Fail, remove staff from different hospital
    @Test
    public void RemoveStaffFromDiffHospital() {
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
}