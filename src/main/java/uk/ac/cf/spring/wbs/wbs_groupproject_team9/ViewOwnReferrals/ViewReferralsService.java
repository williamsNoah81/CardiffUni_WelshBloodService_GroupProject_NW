package uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewOwnReferrals;

import java.util.List;
import java.util.UUID;


public interface ViewReferralsService {

    List<ViewReferralsDTO> getListOfUsersReferrals(UUID userId);
    List<ViewReferralsDTO> getListOfUserEducationnalReferrals(UUID userId);

}

