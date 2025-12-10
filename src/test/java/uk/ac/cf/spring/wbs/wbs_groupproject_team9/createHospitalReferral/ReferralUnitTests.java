package uk.ac.cf.spring.wbs.wbs_groupproject_team9.createHospitalReferral;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.createHospitalReferrals.Referral;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.createHospitalReferrals.ReferralRepository;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.createHospitalReferrals.ReferralService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
public class ReferralUnitTests {

    @Autowired
    private ReferralService refService;

    @Autowired
    private ReferralRepository refRepo;

    //tests the generate code function
    @Test
    public void shouldGenerateCode(){
        Referral ref = new Referral("h","a");
        refService.saveReferral(ref);
        assertTrue(ref.getCode().matches("[a-zA-Z0-9]{6}"));
    }

    //tests the save new hospital function
    @Test
    public void shouldSaveHospital(){
        Referral ref = new Referral("h","a");
        refRepo.saveNew(ref);
        assertTrue(refRepo.getAllReferrals().contains(ref));
    }

    //tests the get hospital/referral function
    @Test
    public void shouldGetHospital(){
        Referral ref = refRepo.getReferral("Hospital 1");
        assertEquals("Hospital 1", ref.getHospital());
    }

}
