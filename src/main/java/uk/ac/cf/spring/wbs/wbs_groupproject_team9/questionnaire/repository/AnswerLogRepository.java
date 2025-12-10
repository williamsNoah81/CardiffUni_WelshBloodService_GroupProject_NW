package uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Question;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.model.AnswerLog;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.model.ReferenceResult;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AnswerLogRepository extends JpaRepository<AnswerLog, UUID> {


    List<AnswerLog> findByReferenceResultOrderByTimestampAsc(ReferenceResult referenceResult);


    Optional<AnswerLog> findByReferenceResultAndQuestion(ReferenceResult referenceResult, Question question);


    void deleteByReferenceResult(ReferenceResult referenceResult);


    //delete all answerlog for the questionnaire that's going to make change about the answers
    @Modifying
    @jakarta.transaction.Transactional
    void deleteByAnswer_Question_Questionnaire_Id(@Param("questionnaireId") UUID questionnaireId);
}
