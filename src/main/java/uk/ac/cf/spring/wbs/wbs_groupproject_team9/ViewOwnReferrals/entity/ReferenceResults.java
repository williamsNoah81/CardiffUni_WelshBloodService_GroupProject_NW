package uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewOwnReferrals.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Questionnaire;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.login.entity.User;


import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@Table(name = "reference_results")
public class ReferenceResults {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.RANDOM)
    @Column(name = "id")
    private UUID id;

    @Column(name = "reference_code")
    private String referenceCode;

    @ManyToOne
    @JoinColumn(name = "questionnaire_id")
    private Questionnaire questionnaire;

    @Column(name = "outcome_code")
    private String outcome;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "is_educational")
    private boolean isEducational;

    @ManyToOne
    @JoinColumn(name = "referencer")
    private User referencer;

}