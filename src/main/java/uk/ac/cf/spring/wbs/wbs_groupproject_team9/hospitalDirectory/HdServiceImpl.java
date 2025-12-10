package uk.ac.cf.spring.wbs.wbs_groupproject_team9.hospitalDirectory;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HdServiceImpl implements HdService {

    private final HdRepository hdRespository;

    public HdServiceImpl(HdRepository hdRespository) {
        this.hdRespository = hdRespository;
    }

    public List<HdDTO> getAllHospitals(){
        return hdRespository.findAllAsDto();
    }

}
