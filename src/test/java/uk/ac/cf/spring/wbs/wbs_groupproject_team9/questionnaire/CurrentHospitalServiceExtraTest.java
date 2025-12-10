package uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Additional CurrentHospitalService tests, used to supplement the analysis of
 * The coverage of the internal branches of getCurrentHospitalReferenceCode().
 */
class CurrentHospitalServiceExtraTest {

    private final JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
    private final CurrentHospitalService service = new CurrentHospitalService(jdbcTemplate);

    private void setAuthenticationEmail(String email) {
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn(email);
        when(auth.isAuthenticated()).thenReturn(true);

        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(auth);

        SecurityContextHolder.setContext(context);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    /**
     * Normal path: It is possible to retrieve a non-empty "reference_code" from the database.
     */
    @Test
    void getCurrentHospitalReferenceCode_returnsRefCode_whenPresent() {
        setAuthenticationEmail("user@example.com");

        when(jdbcTemplate.queryForObject(
                anyString(),
                eq(String.class),
                eq("user@example.com")
        )).thenReturn("STM001");

        String refCode = service.getCurrentHospitalReferenceCode();

        assertEquals("STM001", refCode);

        verify(jdbcTemplate).queryForObject(
                anyString(),
                eq(String.class),
                eq("user@example.com"));
    }

    /**
     * When the reference_code is null or an empty string,
     * An IllegalStateException should be thrown to indicate that the current user does not have a hospital code.
     */
    @Test
    void getCurrentHospitalReferenceCode_throwsIfRefCodeIsNullOrBlank() {
        setAuthenticationEmail("user@example.com");

        when(jdbcTemplate.queryForObject(
                anyString(),
                eq(String.class),
                eq("user@example.com")
        )).thenReturn(null);

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> service.getCurrentHospitalReferenceCode()
        );

        assertEquals("Current user has no hospital reference_code.", ex.getMessage());

        verify(jdbcTemplate).queryForObject(
                anyString(),
                eq(String.class),
                eq("user@example.com"));
    }

    /**
     * When the user cannot be found (EmptyResultDataAccessException occurs),
     * An IllegalStateException should be thrown, with the message including "email".
     */
    @Test
    void getCurrentHospitalReferenceCode_throwsIfUserNotFound() {
        setAuthenticationEmail("missing@example.com");

        when(jdbcTemplate.queryForObject(
                anyString(),
                eq(String.class),
                eq("missing@example.com")
        )).thenThrow(new EmptyResultDataAccessException(1));

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> service.getCurrentHospitalReferenceCode()
        );

        assertTrue(ex.getMessage().contains("No user found for email: missing@example.com"));
        assertTrue(ex.getCause() instanceof EmptyResultDataAccessException);

        verify(jdbcTemplate).queryForObject(
                anyString(),
                eq(String.class),
                eq("missing@example.com"));
    }
}
