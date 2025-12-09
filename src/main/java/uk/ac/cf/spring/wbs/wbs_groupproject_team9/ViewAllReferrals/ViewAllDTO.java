package uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewAllReferrals;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ViewAllDTO {

    private String questionnaireName;
    private String categoryName;
    private String outcomeCode;
    private Timestamp createdAt;
    private String hospitalName;
}
