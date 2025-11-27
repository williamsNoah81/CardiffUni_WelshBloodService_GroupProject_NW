package uk.ac.cf.spring.wbs.wbs_groupproject_team9.Repository;

import uk.ac.cf.spring.wbs.wbs_groupproject_team9.model.Questionnaire;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface QuestionnaireRepository extends JpaRepository<Questionnaire, UUID> {
}
