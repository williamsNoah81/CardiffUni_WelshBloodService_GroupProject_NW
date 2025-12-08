package uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.UUID;


// Represents an answer stored in the db
@Entity
@Table(name = "answers")
@Data
public class Answer {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // The question this is the answer fpr
    @ManyToOne
    @JoinColumn(name = "question_id")
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Question question;

    @Column(name = "answers_text")
    private String answerText;

    // Where this answer takes the user
    @Column(name = "next_questions_id")
    private UUID nextQuestionId;

    @Column(name = "outcome_code")
    private String outcomeCode;
}
