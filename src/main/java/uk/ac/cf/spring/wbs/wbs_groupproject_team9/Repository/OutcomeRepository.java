package uk.ac.cf.spring.wbs.wbs_groupproject_team9.Repository;

import uk.ac.cf.spring.wbs.wbs_groupproject_team9.model.Outcome;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OutcomeRepository extends JpaRepository<Outcome, String> {

    Outcome findByCode(String code);
}
