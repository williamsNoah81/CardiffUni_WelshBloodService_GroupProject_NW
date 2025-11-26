package uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Questionnaire;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

// Interface for looking up questionnaires in the db
public interface QuestionnaireRepository  extends JpaRepository<Questionnaire, UUID> {
    Optional<Questionnaire> findByCategoryName(String categoryName);
}
