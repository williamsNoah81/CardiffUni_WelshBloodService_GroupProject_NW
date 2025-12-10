package uk.ac.cf.spring.wbs.wbs_groupproject_team9.login;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public class UserRepository {
    private final JdbcTemplate jdbc;
    public UserRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void registerUser(String fname, String lname, String email, String password, String roleName, String refCode) {
        String userId = UUID.randomUUID().toString();
        String roleSql = "SELECT id FROM roles WHERE name = ?";
        String roleId = jdbc.queryForObject(roleSql, String.class, roleName);
        String insertSql = "INSERT INTO users (id, first_name, last_name, email, reference_code, password, role_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
        jdbc.update(insertSql, userId, fname, lname, email, refCode, password, roleId);
    }
}
