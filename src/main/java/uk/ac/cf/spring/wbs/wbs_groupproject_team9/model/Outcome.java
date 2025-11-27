package uk.ac.cf.spring.wbs.wbs_groupproject_team9.model;

import jakarta.persistence.*;

@Entity
@Table(name = "outcomes")
public class Outcome {

    @Id
    @Column(name = "code", length = 50, nullable = false)
    private String code;

    @Column(name = "label", length = 255, nullable = false)
    private String label;

    @Column(name = "descriptions")
    private String descriptions;

    public Outcome() {}

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getDescriptions() {
        return descriptions;
    }

    public void setDescriptions(String descriptions) {
        this.descriptions = descriptions;
    }
}
