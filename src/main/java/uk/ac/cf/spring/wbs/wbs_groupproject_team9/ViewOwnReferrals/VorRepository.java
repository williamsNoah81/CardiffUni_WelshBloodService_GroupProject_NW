package uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewOwnReferrals;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface VorRepository extends JpaRepository<VorDTO, UUID> {


    @Query("SELECT new uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewOwnReferrals.VorDTO(" +
            "myQuestionnaire.name, " +
            "myCat.name, " +
            "myRefType.name, " +
            "myResult.outcome, " +
            "myResult.createdAt) " +

            "FROM ReferenceResultsEntity myResult " +

            // CHANGE THIS LINE
            // Old: JOIN myResult.questionnaireId ...
            // New: Use the variable name you created in Step 1 ("questionnaire")
            "JOIN myResult.questionnaire myQuestionnaire " +

            "JOIN myQuestionnaire.category myCat " +
            "JOIN myResult.referenceType myRefType " +
            "WHERE myResult.referencer = :userId " +
            "AND myRefType.name = 'REAL'")
    List<VorDTO> findMyRealReferrals(@Param("userId") UUID userId);

}
