package uk.ac.cf.spring.wbs.wbs_groupproject_team9.login;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import java.io.IOException;
import java.util.Set;

public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException{
        String selectedRole = request.getParameter("role");

        Set<String> authorities = AuthorityUtils.authorityListToSet(authentication.getAuthorities());

        if ("LAB".equals(selectedRole)) {
            if (authorities.contains("ROLE_LAB_WORKER")) {
                response.sendRedirect("/home/lab");
            } else {
                response.sendRedirect("/login?error=role_mismatch");
            }

        } else if ("ADMIN".equals(selectedRole)) {
            if (authorities.contains("ROLE_HOSPITAL_ADMIN")) {
                response.sendRedirect("/home/hospital");
            } else {
                response.sendRedirect("/login?error=role_mismatch");
            }

        } else if ("HOSPITAL".equals(selectedRole)) {
            if (authorities.contains("ROLE_HOSPITAL_USER")) {
                response.sendRedirect("/home/hospital");
            } else {
                response.sendRedirect("/login?error=role_mismatch");
            }
        } else {
            response.sendRedirect("/login?error=no_role_selected");
        }
    }
}


