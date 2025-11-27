package uk.ac.cf.spring.wbs.wbs_groupproject_team9.model;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "answers")
public class Answer {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @Column(name = "answers_text", nullable = false, length = 255)
    private String answersText;

    @ManyToOne
    @JoinColumn(name = "next_question_id")
    private Question nextQuestion;

    @ManyToOne
    @JoinColumn(name = "outcome_code")
    private Outcome outcome;   // can be null if not terminal

    public Answer() {}

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Question getQuestion() {
        return question;
    }

    public void setQuestion(Question question) {
        this.question = question;
    }

    public String getAnswersText() {
        return answersText;
    }

    public void setAnswersText(String answersText) {
        this.answersText = answersText;
    }

    public Question getNextQuestion() {
        return nextQuestion;
    }

    public void setNextQuestion(Question nextQuestion) {
        this.nextQuestion = nextQuestion;
    }

    public Outcome getOutcome() {
        return outcome;
    }

    public void setOutcome(Outcome outcome) {
        this.outcome = outcome;
    }
}
