package uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewOwnReferrals.DTO;

import lombok.*;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ViewOwnReferralsDTO {

    private String questionnaireName;

    private String categoryName;

    private boolean isEducational;

    private String outcomeCode;

    private LocalDateTime createdAt;

}
