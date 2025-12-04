package uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm;

import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Answer;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Category;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Question;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Questionnaire;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import java.util.ArrayList;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("dev")
public class QuestionnaireRepositoryTest {

    @Autowired
    private QuestionnaireRepository questionnaireRepository;

    @Autowired
    private TestEntityManager entityManager;

    // this test checks that next question links are cleared in the db
    @Test
    public void shouldClearNextQuestionIdLinks() {
        // create a questionnaire and category
        Category category = new Category();
        category.setName("Test Category");
        entityManager.persist(category);

        Questionnaire form = new Questionnaire();
        form.setName("Repo Test Quiz");
        // link questionnaire to category
        form.setCategory(category);
        form = questionnaireRepository.save(form);

        // create questions
        Question questionOne = new Question();
        questionOne.setQuestionnaire(form);
        questionOne.setQuestionText("Q1");
        Question questionTwo = new Question();
        questionTwo.setQuestionnaire(form);
        questionTwo.setQuestionText("Q2");

        // attach questions to form
        form.setQuestions(new ArrayList<>(List.of(questionOne, questionTwo)));
        // save questionnaire
        form = questionnaireRepository.save(form);
        // get the questions from the saved form
        questionOne = form.getQuestions().get(0);
        questionTwo = form.getQuestions().get(1);

        // create answer with next question set
        Answer answer = new Answer();
        answer.setQuestion(questionOne);
        answer.setAnswerText("Go to Q2");
        // set the next question id to the real id of question two
        answer.setNextQuestionId(questionTwo.getId());

        // attach answer and questions
        questionOne.setAnswers(new ArrayList<>(List.of(answer)));
        // save form again so the answer and link are stored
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
