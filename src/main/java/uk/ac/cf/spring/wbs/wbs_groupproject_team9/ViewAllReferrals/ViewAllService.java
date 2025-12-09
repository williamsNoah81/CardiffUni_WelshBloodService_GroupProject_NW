package uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewAllReferrals;

import uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewOwnReferrals.VorDTO;

import java.util.List;

public interface ViewAllService {
    List<ViewAllDTO> getListOfReferrals();
}
