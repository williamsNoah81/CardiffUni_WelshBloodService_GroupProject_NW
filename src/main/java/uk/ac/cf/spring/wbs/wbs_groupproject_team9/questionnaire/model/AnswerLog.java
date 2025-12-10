package uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.model;

import jakarta.persistence.*;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Answer;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Question;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "answer_logs")
public class AnswerLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "reference_result_id", nullable = false)
    private ReferenceResult referenceResult;

    @ManyToOne
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @ManyToOne
    @JoinColumn(name = "answer_id", nullable = false)
    private Answer answer;

    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public ReferenceResult getReferenceResult() {
        return referenceResult;
    }

    public void setReferenceResult(ReferenceResult referenceResult) {
        this.referenceResult = referenceResult;
    }

    public Question getQuestion() {
        return question;
    }

    public void setQuestion(Question question) {
        this.question = question;
    }

    public Answer getAnswer() {
        return answer;
    }

    public void setAnswer(Answer answer) {
        this.answer = answer;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
