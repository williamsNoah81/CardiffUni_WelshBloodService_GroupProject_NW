package uk.ac.cf.spring.wbs.wbs_groupproject_team9.hospitalDirectory;

import org.springframework.stereotype.Service;

import java.util.List;

public interface HdService {

    List<HdDTO> getAllHospitals();

}
