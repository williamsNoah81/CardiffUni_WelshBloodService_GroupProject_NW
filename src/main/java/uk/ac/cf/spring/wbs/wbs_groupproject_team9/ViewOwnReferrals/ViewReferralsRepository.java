package uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewOwnReferrals;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewOwnReferrals.DTO.ViewOwnReferralsDTO;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewOwnReferrals.entity.ReferenceResults;

import java.util.List;
import java.util.UUID;

public interface ViewReferralsRepository extends JpaRepository<ReferenceResults, UUID> {


    @Query("""
        SELECT new uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewOwnReferrals.DTO.ViewOwnReferralsDTO(
            q.name,
            c.name,
            r.isEducational,
            r.outcome,
            r.createdAt
        )
        FROM ReferenceResults r
        JOIN r.questionnaire q
        JOIN q.category c
        WHERE r.referencer = :userId
        AND r.isEducational = false
    """)
    List<ViewOwnReferralsDTO> findMyRealReferrals(@Param("userId") UUID userId);

    @Query("""
        SELECT new uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewOwnReferrals.DTO.ViewOwnReferralsDTO(
            q.name,
            c.name,
            r.isEducational,
            r.outcome,
            r.createdAt
        )
        FROM ReferenceResults r
        JOIN r.questionnaire q
        JOIN q.category c
        WHERE r.referencer = :userId
        AND r.isEducational = true
    """)
    List<ViewOwnReferralsDTO> findMyEducationalReferrals(@Param("userId") UUID userId);

}
