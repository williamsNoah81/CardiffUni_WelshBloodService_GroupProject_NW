package uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.model.Outcome;

@Repository
public interface OutcomeRepository extends JpaRepository<Outcome, String> {
}
