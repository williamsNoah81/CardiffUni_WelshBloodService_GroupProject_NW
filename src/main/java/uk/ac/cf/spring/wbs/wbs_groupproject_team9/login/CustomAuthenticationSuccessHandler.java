package uk.ac.cf.spring.wbs.wbs_groupproject_team9.login;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.login.entity.User;

import java.io.IOException;
import java.util.Optional;
import java.util.Set;

public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private final UserRepositoryJPA userRepository;
    private final RoleRepositoryJPA roleRepository;

    public CustomAuthenticationSuccessHandler(UserRepositoryJPA userRepository, RoleRepositoryJPA roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException{
        String selectedRole = request.getParameter("role");

        HttpSession session = request.getSession();

        Set<String> authorities = AuthorityUtils.authorityListToSet(authentication.getAuthorities());

        if ("LAB".equals(selectedRole)) {
            if (authorities.contains("ROLE_LAB_WORKER")) {
                response.sendRedirect("/home/lab");
            } else {
                response.sendRedirect("/login?error=role_mismatch");
            }
        } else if ("HOSPITAL".equals(selectedRole)) {
            if (authorities.contains("ROLE_HOSPITAL_USER")) {
                Optional<User> user = userRepository.findByEmail(authentication.getName());
                session.setAttribute("userId", user.get().getId());
                session.setAttribute("userRole", roleRepository.findById(user.get().getRoleId()) );
                response.sendRedirect("/home/hospital");
            } else {
                response.sendRedirect("/login?error=role_mismatch");
            }
        } else {
            response.sendRedirect("/login?error=no_role_selected");
        }
    }
}


