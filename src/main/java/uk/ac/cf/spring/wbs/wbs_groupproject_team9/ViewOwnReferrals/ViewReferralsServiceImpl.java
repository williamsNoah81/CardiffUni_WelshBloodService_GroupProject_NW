package uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewOwnReferrals;


import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;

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
    public List<ViewReferralsDTO> getListOfUsersReferrals(UUID userId) {

        try {
            List<ViewReferralsDTO> results = vorRepo.findMyRealReferrals(userId);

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
    public List<ViewReferralsDTO> getListOfUserEducationnalReferrals(UUID userId) {
        try {
            List<ViewReferralsDTO> results = vorRepo.findMyEducationalReferrals(userId);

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

}
