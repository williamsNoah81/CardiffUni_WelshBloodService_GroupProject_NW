package uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewAllReferrals;

import org.springframework.stereotype.Service;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.createHospitalReferrals.ReferralRepository;

import java.util.List;

@Service
public class ViewAllServiceImpl implements ViewAllService {

    private final ViewAllRepository vaRepository;

    public ViewAllServiceImpl(ViewAllRepository vaRepository) {
        this.vaRepository = vaRepository;
    }

    public List<ViewAllDTO> getListOfReferrals() {
        return vaRepository.getListOfReferrals();
    }
}
