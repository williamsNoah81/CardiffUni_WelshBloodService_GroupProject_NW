package uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewOwnReferrals;


import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
public class VorServiceImpl implements VorService{

    private final VorRepository vorRepo;

    public VorServiceImpl(VorRepository vorRepo) {
        this.vorRepo = vorRepo;
    }

    @Override
    public List<VorDTO> getListOfUsersReferrals(UUID userId) {

        try {
            List<VorDTO> results = vorRepo.findMyRealReferrals(userId);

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
