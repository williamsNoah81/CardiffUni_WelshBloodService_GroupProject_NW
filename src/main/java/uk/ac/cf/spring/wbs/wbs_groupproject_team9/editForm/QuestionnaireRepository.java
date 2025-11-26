package uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Questionnaire;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

// Interface for looking up questionnaires in the db
public interface QuestionnaireRepository  extends JpaRepository<Questionnaire, UUID> {
    Optional<Questionnaire> findByCategoryName(String categoryName);

    // Clears NextQuestionId for answers
    @Modifying
    @Query("UPDATE Answer a SET a.nextQuestionId = NULL WHERE a.question.id IN (SELECT q.id FROM Question q WHERE q.questionnaire.id = :questionnaireId)")
    void clearAnswerLinks(@Param("questionnaireId") UUID questionnaireId);
}
