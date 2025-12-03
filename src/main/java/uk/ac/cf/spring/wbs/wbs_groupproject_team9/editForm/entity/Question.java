package uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.List;
import java.util.UUID;

// Represents a question in the db
@Entity
@Table(name = "questions")
@Data
public class Question {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "question", columnDefinition = "TEXT")
    private String questionText;

    @Column(name = "additional_info", columnDefinition ="TEXT")
    private String questionInfo;

    @Column(name = "question_order")
    private int questionsOrder;
    // The questionnaire this question is from
    @ManyToOne
    @JoinColumn(name = "questionnaire_id")
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Questionnaire questionnaire;

    // The answers for the question
    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Answer> answers;
}
