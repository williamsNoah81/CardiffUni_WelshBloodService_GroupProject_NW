package uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class CurrentHospitalServiceTest {

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getCurrentHospitalReferenceCode_returnsCodeForAuthenticatedUser() {
        JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
        CurrentHospitalService service = new CurrentHospitalService(jdbcTemplate);

        // Mock authenticated user in SecurityContext
        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getPrincipal()).thenReturn("user@example.com");
        when(auth.getName()).thenReturn("user@example.com");

        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(context);

        // Mock DB lookup
        when(jdbcTemplate.queryForObject(
                anyString(),
                eq(String.class),
                eq("user@example.com")))
                .thenReturn("STM001");

        String refCode = service.getCurrentHospitalReferenceCode();

        assertEquals("STM001", refCode);

        verify(jdbcTemplate).queryForObject(
                anyString(),
                eq(String.class),
                eq("user@example.com"));
    }
}
