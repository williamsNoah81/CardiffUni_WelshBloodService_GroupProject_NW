package uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;

// Represents a questionnaire in the db
@Entity
@Table(name = "questionnaire")
@Data
public class Questionnaire {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String name;

    // Category of the questionnaire
    @OneToOne
    @JoinColumn(name = "category_id")
    private Category category;

    @Column(name = "start_statement")
    private String startStatement;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    // Questions in the questionnaire
    @OneToMany(mappedBy = "questionnaire", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderColumn(name = "question_order")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Question> questions;
}
