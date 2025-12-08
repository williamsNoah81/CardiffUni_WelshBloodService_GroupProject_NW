package uk.ac.cf.spring.wbs.wbs_groupproject_team9.hospitalDirectory;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;



import java.util.List;
import java.util.UUID;


public interface HdRepository extends JpaRepository<HdEntity, UUID> {

    @Query("SELECT new uk.ac.cf.spring.wbs.wbs_groupproject_team9.hospitalDirectory.HdDTO(h.name, h.referralCode) FROM HdEntity h")
    List<HdDTO> findAllAsDto();





}
