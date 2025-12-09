package uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewOwnReferrals;


import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewOwnReferrals.DTO.ViewAllReferralsDTO;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewOwnReferrals.DTO.ViewOwnReferralsDTO;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
public class ViewReferralsServiceImpl implements ViewReferralsService {

    private final ViewReferralsRepository vorRepo;

    public ViewReferralsServiceImpl(ViewReferralsRepository vorRepo) {
        this.vorRepo = vorRepo;
    }

    @Override
    public List<ViewOwnReferralsDTO> getListOfUsersReferrals(UUID userId) {

        try {
            List<ViewOwnReferralsDTO> results = vorRepo.findMyRealReferrals(userId);

            if (results.isEmpty()) {
                return Collections.emptyList();
            }

            return results;
        } catch (Exception e) {

            System.out.println("Error fetching referrals: " + userId + e );

            RequestContextHolder.currentRequestAttributes().getSessionId();

            return Collections.emptyList();
        }

    }

    @Override
    public List<ViewOwnReferralsDTO> getListOfUserEducationalReferrals(UUID userId) {
        try {
            List<ViewOwnReferralsDTO> results = vorRepo.findMyEducationalReferrals(userId);

            if (results.isEmpty()) {
                return Collections.emptyList();
            }

            return results;
        } catch (Exception e) {

            System.out.println("Error fetching referrals: " + userId + e );

            RequestContextHolder.currentRequestAttributes().getSessionId();

            return Collections.emptyList();
        }
    }

    @Override
    public List<ViewAllReferralsDTO> getListOfAllReferralsForHospitalCode(String referenceCode) {
        try {
            List<ViewAllReferralsDTO> results = vorRepo.findAllRealReferrals(referenceCode);

            if (results.isEmpty()) {
                return Collections.emptyList();
            }

            return results;
        } catch (Exception e) {

            System.out.println("Error fetching referrals: " + referenceCode + e );

            RequestContextHolder.currentRequestAttributes().getSessionId();

            return Collections.emptyList();
        }
    }

    @Override
    public List<ViewAllReferralsDTO> getListOfAllEducationalReferralsForHospitalCode(String referenceCode) {
        try {
            List<ViewAllReferralsDTO> results = vorRepo.findAllEducationalReferrals(referenceCode);

            if (results.isEmpty()) {
                return Collections.emptyList();
            }

            return results;
        } catch (Exception e) {

            System.out.println("Error fetching referrals: " + referenceCode + e );

            RequestContextHolder.currentRequestAttributes().getSessionId();

            return Collections.emptyList();
        }
    }


}
