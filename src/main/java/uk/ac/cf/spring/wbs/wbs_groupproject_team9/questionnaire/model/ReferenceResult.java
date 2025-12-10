package uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.model;

import jakarta.persistence.*;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Questionnaire;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.login.entity.User;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "reference_results")
public class ReferenceResult {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "reference_code", nullable = false, length = 50)
    private String referenceCode;

    @ManyToOne
    @JoinColumn(name = "questionnaire_id", nullable = false)
    private Questionnaire questionnaire;

    @Column(name = "is_educational", nullable = false, length = 50)
    private Boolean isEducational;

    @Column(name = "outcome_code", nullable = false, length = 50)
    private String outcomeCode;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "referencer")
    private UUID referencer;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getReferenceCode() {
        return referenceCode;
    }

    public void setReferenceCode(String referenceCode) {
        this.referenceCode = referenceCode;
    }

    public Questionnaire getQuestionnaire() {
        return questionnaire;
    }

    public void setQuestionnaire(Questionnaire questionnaire) {
        this.questionnaire = questionnaire;
    }

    public Boolean getIsEducational() {return isEducational;}

    public void setIsEducational(Boolean isEducational) {this.isEducational= isEducational;}

    public String getOutcomeCode() {
        return outcomeCode;
    }

    public void setOutcomeCode(String outcomeCode) {
        this.outcomeCode = outcomeCode;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setReferencer(UUID referencer) { this.referencer = referencer; }
}
