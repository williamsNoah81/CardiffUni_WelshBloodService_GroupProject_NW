package uk.ac.cf.spring.wbs.wbs_groupproject_team9.login;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
public class RegistrationService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void register(UserRegistrationForm form) {
//      The password encoder is used so that the inputted password
//      is not stored as plain text and cannot be identified
        String encodedPass = passwordEncoder.encode(form.getPassword());
        String dbRole = "";
        String refCode = null;
        if ("LAB".equals(form.getRole())) {
            dbRole = "LAB_WORKER";
            refCode = null;
        } else if ("ADMIN".equals(form.getRole())) {
            dbRole = "HOSPITAL_ADMIN";
            refCode = form.getHospitalRefCode();
        }
        userRepository.registerUser(form.getFirstName(), form.getLastName(), form.getEmail(), encodedPass, dbRole, refCode);
    }
}
