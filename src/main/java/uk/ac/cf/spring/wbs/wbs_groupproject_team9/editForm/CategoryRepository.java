package uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Category;

import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository  extends JpaRepository<Category, UUID> {
    Optional<Category> findByName(String name);
}
