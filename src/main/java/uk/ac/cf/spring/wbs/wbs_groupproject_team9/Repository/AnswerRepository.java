package uk.ac.cf.spring.wbs.wbs_groupproject_team9.Repository;

import uk.ac.cf.spring.wbs.wbs_groupproject_team9.model.Answer;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.model.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AnswerRepository extends JpaRepository<Answer, UUID> {

    List<Answer> findByQuestion(Question question);
}
