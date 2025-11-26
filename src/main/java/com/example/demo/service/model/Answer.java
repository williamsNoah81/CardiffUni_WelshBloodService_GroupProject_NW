package com.example.demo.service.model;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "answers")
public class Answer {

    @Id
    @Column(name = "id")
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @Column(name = "answers_text", nullable = false)
    private String text;

    @ManyToOne
    @JoinColumn(name = "next_questions_id")
    private Question nextQuestion;

    @Column(name = "outcome_code")
    private String outcomeCode; // not used for now

    // getters & setters

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public Question getQuestion() { return question; }
    public void setQuestion(Question question) { this.question = question; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public Question getNextQuestion() { return nextQuestion; }
    public void setNextQuestion(Question nextQuestion) { this.nextQuestion = nextQuestion; }

    public String getOutcomeCode() { return outcomeCode; }
    public void setOutcomeCode(String outcomeCode) { this.outcomeCode = outcomeCode; }
}
