package uk.ac.cf.spring.wbs.wbs_groupproject_team9.hospitalDirectory;

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.createHospitalReferrals.Referral;

import java.util.List;
import java.util.UUID;

@Repository
public interface HdRepository extends ListCrudRepository<HdEntity, UUID> {


    @Query("""
        SELECT
            name as name,
            reference_code as code
            from "hospitals"
    """)
    List<HdDTO> findAllAsDto();





}
