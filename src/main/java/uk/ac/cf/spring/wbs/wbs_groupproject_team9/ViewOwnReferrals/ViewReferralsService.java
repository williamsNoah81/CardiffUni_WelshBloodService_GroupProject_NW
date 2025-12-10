package uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewOwnReferrals;

import uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewOwnReferrals.DTO.ViewAllReferralsDTO;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewOwnReferrals.DTO.ViewOwnReferralsDTO;

import java.util.List;
import java.util.UUID;


public interface ViewReferralsService {

    List<ViewOwnReferralsDTO> getListOfUsersReferrals(UUID userId);
    List<ViewOwnReferralsDTO> getListOfUserEducationalReferrals(UUID userId);
    List<ViewAllReferralsDTO> getListOfAllReferralsForHospitalCode(String referenceCode);
    List<ViewAllReferralsDTO> getListOfAllEducationalReferralsForHospitalCode(String referenceCode);

}

