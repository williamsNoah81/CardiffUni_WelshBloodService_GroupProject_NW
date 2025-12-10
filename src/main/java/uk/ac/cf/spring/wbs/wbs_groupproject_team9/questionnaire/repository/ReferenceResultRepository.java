package uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.model.ReferenceResult;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReferenceResultRepository extends JpaRepository<ReferenceResult, UUID> {

    /**
     * Pending run for this questionnaire + hospital.
     * Pending is represented by outcome_code = 'PENDING'.
     */
    Optional<ReferenceResult> findFirstByQuestionnaire_IdAndReferenceCodeAndOutcomeCodeAndIsEducational(
            UUID questionnaireId,
            String referenceCode,
            String outcomeCode,
            Boolean isEducational
    );

    /**
     * Any pending run for this hospital (any questionnaire).
     * Used on hospital home page popup.
     */
    Optional<ReferenceResult> findFirstByReferenceCodeAndOutcomeCode(
            String referenceCode,
            String outcomeCode
    );
}
