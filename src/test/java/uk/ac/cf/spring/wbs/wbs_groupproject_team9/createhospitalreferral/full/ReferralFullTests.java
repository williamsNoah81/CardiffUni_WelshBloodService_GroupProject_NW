package uk.ac.cf.spring.wbs.wbs_groupproject_team9.createhospitalreferral.full;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.referrals.Referral;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.referrals.ReferralService;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
public class ReferralFullTests {

    @Autowired
    private ReferralService refService;

    @Test
    public void shouldGenerateCode(){
        Referral ref = new Referral("h","a");
        refService.saveCode(ref);
        assertTrue(ref.getCode().matches("[a-zA-Z0-9]{6}"));
    }

}
