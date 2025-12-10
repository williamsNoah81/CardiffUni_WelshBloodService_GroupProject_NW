package uk.ac.cf.spring.wbs.wbs_groupproject_team9.login;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.relational.core.sql.In;
import org.springframework.stereotype.Repository;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.login.entity.Role;

@Repository
public interface RoleRepositoryJPA extends JpaRepository<Role, Integer> {


    Role findById(int id);

}
