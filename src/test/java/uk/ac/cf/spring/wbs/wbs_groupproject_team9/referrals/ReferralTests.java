package uk.ac.cf.spring.wbs.wbs_groupproject_team9.referrals;


import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ReferralTests {

    @Test
    public void shouldGenerateCode(){
        Referral ref = new Referral("h","a");
        ref.generateCode();
        assertTrue(ref.getCode().matches("[a-zA-Z0-9]{6}"));
    }
}
