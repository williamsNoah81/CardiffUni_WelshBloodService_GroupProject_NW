package uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewOwnReferrals;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewOwnReferrals.entity.ReferenceResults;

import java.util.List;
import java.util.UUID;

public interface VorRepository extends JpaRepository<ReferenceResults, UUID> {


    @Query("""
        SELECT new uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewOwnReferrals.VorDTO(
            q.name,
            c.name,
            rt.name,
            r.outcome,
            r.createdAt
        )
        FROM ReferenceResults r
        JOIN r.questionnaire q
        JOIN q.category c
        JOIN r.referenceType rt
        WHERE r.referencer = :userId
        AND rt.name = 'REAL'
    """)
    List<VorDTO> findMyRealReferrals(@Param("userId") UUID userId);

}
