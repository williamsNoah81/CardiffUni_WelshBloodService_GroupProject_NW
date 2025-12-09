package uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewAllReferrals;

import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ViewAllRepositoryImpl implements ViewAllRepository {
    public List<ViewAllDTO> getListOfReferrals() {
        return List.of();
    }
}
