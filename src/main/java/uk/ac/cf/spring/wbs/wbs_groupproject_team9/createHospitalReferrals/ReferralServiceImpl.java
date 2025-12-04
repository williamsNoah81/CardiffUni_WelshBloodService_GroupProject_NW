package uk.ac.cf.spring.wbs.wbs_groupproject_team9.createHospitalReferrals;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;

@Service
public class ReferralServiceImpl implements ReferralService {

    private final ReferralRepository referralRepository;

    public ReferralServiceImpl(ReferralRepository referralRepository) {
        this.referralRepository = referralRepository;
    }

    public void save(Referral referral) {
        //If the hospital is new, the function would be saved
        //if it already exists, it will be updated
        if (referralRepository.isNew(referral)) {
            referralRepository.saveNew(referral);
        } else {
            referralRepository.update(referral);
        }
    }

    public Referral getReferral(String hospital) { return referralRepository.getReferral(hospital);
    }

    public List<Referral> getAllReferrals() {
        return referralRepository.getAllReferrals();
    }

    public void saveReferral(Referral referral) {
        //generates a code before saving referral
        String refCode = generateCode();
        referral.setCode(refCode);
        save(referral);
    }

    public String generateCode (){
        StringBuilder code = new StringBuilder();
        Random rand = new Random();
        //String that contain all lower and upper case letters,
        //that can be chosen randomly from
        String letters = "abcdefghijklmnopqrstuvwxyz";
        String upperLetters = letters.toUpperCase();
        String refCode = "";

        //will repeat until code is unique
        do {
            //creates a random code of six length
            //randomly chooses a number, lowercase or uppercase letter to add to the code
            for (int i = 0; i < 6; i++){
                if (rand.nextInt(0,3) == 0){
                    code.append(rand.nextInt(0,9));
                } else if (rand.nextInt(0,3) == 1){
                    int index = rand.nextInt(0,letters.length());
                    code.append(letters.charAt(index));
                } else {
                    int index = rand.nextInt(0,upperLetters.length());
                    code.append(upperLetters.charAt(index));
                }
            }
            refCode = code.toString();
        } while (!referralRepository.isUnique(refCode));
        return refCode;
    }


}
