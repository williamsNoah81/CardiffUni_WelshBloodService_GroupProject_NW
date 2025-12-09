package uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewAllReferrals;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ViewAllDTO {

    private String questionnaireName;
    private String categoryName;
    private String outcomeCode;
    private LocalDateTime createdAt;
    private String hospitalName;
}
