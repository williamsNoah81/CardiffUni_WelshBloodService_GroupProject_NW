package uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Question;

import java.util.List;
import java.util.UUID;

@Repository
public interface QuestionRepository extends JpaRepository<Question, UUID> {

    List<Question> findByQuestionnaire_IdOrderByQuestionsOrderAsc(UUID questionnaireId);
}
