package uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm;

import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Answer;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Question;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Questionnaire;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
public class QuestionnaireRepositoryTest {

    @Autowired
    private QuestionnaireRepository questionnaireRepository;

    @Autowired
    private TestEntityManager entityManager;

    // this test checks that next question links are cleared in the db
    @Test
    public void shouldClearNextQuestionIdLinks() {
        // create a questionnaire
        Questionnaire form = new Questionnaire();
        form.setName("Repo Test Quiz");
        form = questionnaireRepository.save(form);

        // create questions
        Question questionOne = new Question();
        questionOne.setQuestionnaire(form);
        questionOne.setQuestionText("Q1");
        Question questionTwo = new Question();
        questionTwo.setQuestionnaire(form);
        questionTwo.setQuestionText("Q2");

        // create answer with next question set
        Answer answer = new Answer();
        answer.setQuestion(questionOne);
        answer.setAnswerText("Go to Q2");
        answer.setNextQuestionId(UUID.randomUUID());

        // attach answer and questions
        questionOne.setAnswers(new ArrayList<>(List.of(answer)));
        form.setQuestions(new ArrayList<>(List.of(questionOne, questionTwo)));

        questionnaireRepository.save(form);

        // run the repo method
        questionnaireRepository.clearAnswerLinks(form.getId());
        entityManager.flush();
        entityManager.clear();

        // load questionnaire again
        Questionnaire savedForm = questionnaireRepository.findById(form.getId()).get();
        Answer savedAnswer = savedForm.getQuestions().get(0).getAnswers().get(0);

        // check that next question link is removed
        assertThat(savedAnswer.getNextQuestionId()).isNull();
    }
}