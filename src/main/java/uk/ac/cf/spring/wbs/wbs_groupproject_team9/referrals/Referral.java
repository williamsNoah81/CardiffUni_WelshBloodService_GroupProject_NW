package uk.ac.cf.spring.wbs.wbs_groupproject_team9.referrals;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Random;

@Data
@AllArgsConstructor
public class Referral {
    private String Hospital;
    private String Code;

    public String generateCode(){
        StringBuilder code = new StringBuilder();
        Random rand = new Random();
        String letters = "abcdefghijklmnopqrstuvwxyz";
        String upperLetters = letters.toUpperCase();

//      creates a random code of six length
//      randomly chooses a number, lowercase or uppercase letter to add to the code
        for (int i = 0; i < 6; i++){
            if (rand.nextInt(0,3) == 0){
                code.append(rand.nextInt(0,9));
            } else if (rand.nextInt(0,3) == 1){
                int index = rand.nextInt(1,letters.length());
                code.append(letters.charAt(index));
            } else {
                int index = rand.nextInt(1,letters.length());
                code.append(upperLetters.charAt(index));
            }
        }
        String refCode = code.toString();
        this.Code = refCode;
        System.out.println(refCode);
        return refCode;
    }
}
