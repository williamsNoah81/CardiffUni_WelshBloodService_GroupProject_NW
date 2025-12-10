package uk.ac.cf.spring.wbs.wbs_groupproject_team9.login;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

import javax.sql.DataSource;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Fpr enabling SSL in production
    @Value("${server.ssl.enabled:false}")
    private boolean sslEnabled;

    @Bean
    public UserDetailsService userDetailsService(DataSource dataSource) {
        JdbcUserDetailsManager manager = new JdbcUserDetailsManager(dataSource);
        manager.setUsersByUsernameQuery(
                "SELECT email, password, true FROM users WHERE email = ?"
        );

        manager.setAuthoritiesByUsernameQuery(
                "SELECT u.email, CONCAT('ROLE_', r.name) " +
                        "FROM users u " +
                        "INNER JOIN roles r ON u.role_id = r.id " +
                        "WHERE u.email = ?"
        );
        return manager;
    }

    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler(UserRepositoryJPA userRepositoryJPA, RoleRepositoryJPA roleRepositoryJPA) {
        return new uk.ac.cf.spring.wbs.wbs_groupproject_team9.login.CustomAuthenticationSuccessHandler(userRepositoryJPA, roleRepositoryJPA);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, UserRepositoryJPA userRepositoryJPA, RoleRepositoryJPA roleRepositoryJPA) throws Exception {
        http
                // Https for production, http for tests
                .requiresChannel(channel ->{
                        if (sslEnabled) {
                                channel.anyRequest().requiresSecure();
                            }
                        })
                .authorizeHttpRequests(request -> request
                        .requestMatchers("/h2-console/**").permitAll()
                        .requestMatchers("/login", "/signup", "/h2-console", "/styles/**", "/images/**").permitAll()
                        .requestMatchers("/home/lab/**", "/edit-form", "/editForm/**", "/api/**").hasRole("LAB_WORKER")
                        .requestMatchers("/home/hospital/**").hasAnyRole("HOSPITAL_ADMIN", "HOSPITAL_USER")
                        .requestMatchers("/hospital-admin/**").hasRole("HOSPITAL_ADMIN")

                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .successHandler(authenticationSuccessHandler(userRepositoryJPA, roleRepositoryJPA))
                        .permitAll()
                )

                // Enabling csrf
                .csrf(csrf -> csrf
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                )
                .headers(headers -> headers
                        .frameOptions(frameOptions -> frameOptions.sameOrigin())
                );
        return http.build();
    }
}