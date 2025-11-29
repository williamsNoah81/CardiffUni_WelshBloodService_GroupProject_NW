package uk.ac.cf.spring.wbs.wbs_groupproject_team9.ViewOwnReferrals;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;


import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@Table(name = "reference_results")
public class ReferenceResultsEntity {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.RANDOM)
    @Column(name = "id")
    private UUID id;

    @Column(name = "reference_code")
    private String referenceCode;

    @Column(name = "questionnaire_id")
    private UUID questionnaireId;

    @Column(name = "outcome_code")
    private String outcome;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "reference_type")
    private int referenceType;

    @Column(name = "referencer")
    private UUID referencer;

}