package uk.ac.cf.spring.wbs.wbs_groupproject_team9.Repository;

import uk.ac.cf.spring.wbs.wbs_groupproject_team9.model.AnswerLog;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.model.Question;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.model.Questionnaire;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AnswerLogRepository extends JpaRepository<AnswerLog, UUID> {

    List<AnswerLog> findBySessionKeyAndQuestionnaireOrderByAnsweredAtAsc(
            String sessionKey,
            Questionnaire questionnaire
    );

    Optional<AnswerLog> findBySessionKeyAndQuestionnaireAndQuestion(
            String sessionKey,
            Questionnaire questionnaire,
            Question question
    );
}
