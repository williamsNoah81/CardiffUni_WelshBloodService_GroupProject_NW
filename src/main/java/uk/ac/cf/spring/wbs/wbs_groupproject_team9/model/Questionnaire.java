package uk.ac.cf.spring.wbs.wbs_groupproject_team9.model;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "questionnaires")
public class Questionnaire {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    public Questionnaire() {}

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
