package uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewOwnReferrals.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ViewAllReferralsDTO {

    private String referrersFirstName;

    private String referrersLastName;

    private String questionnaireName;

    private String categoryName;

    private String outcomeCode;

    private LocalDateTime createdAt;

}
