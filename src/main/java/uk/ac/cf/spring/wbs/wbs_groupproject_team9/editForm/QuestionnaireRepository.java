package uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Questionnaire;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface QuestionnaireRepository extends JpaRepository<Questionnaire, UUID> {

    Optional<Questionnaire> findByCategoryName(String categoryName);

    @Modifying
    @Query("UPDATE Answer a SET a.nextQuestionId = NULL " +
            "WHERE a.question.id IN (" +
            "   SELECT q.id FROM Question q WHERE q.questionnaire.id = :questionnaireId" +
            ")")
    void clearAnswerLinks(@Param("questionnaireId") UUID questionnaireId);

    @Query(value =
            "SELECT q.* FROM questionnaire q " +
                    "WHERE EXISTS (" +
                    "   SELECT 1 FROM questions qu WHERE qu.questionnaire_id = q.id" +
                    ")",
            nativeQuery = true)
    List<Questionnaire> findAllWithQuestions();
}