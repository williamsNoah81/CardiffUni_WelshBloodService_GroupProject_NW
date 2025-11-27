package uk.ac.cf.spring.wbs.wbs_groupproject_team9.Service;

import uk.ac.cf.spring.wbs.wbs_groupproject_team9.Repository.AnswerRepository;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.Repository.QuestionRepository;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.Repository.QuestionnaireRepository;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.model.Answer;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.model.Question;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.model.Questionnaire;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class QuestionService {

    private final QuestionnaireRepository questionnaireRepository;
    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;

    public QuestionService(QuestionnaireRepository questionnaireRepository,
                           QuestionRepository questionRepository,
                           AnswerRepository answerRepository) {
        this.questionnaireRepository = questionnaireRepository;
        this.questionRepository = questionRepository;
        this.answerRepository = answerRepository;
    }

    public Questionnaire getQuestionnaire(UUID id) {
        return questionnaireRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Questionnaire not found: " + id));
    }

    public Question getFirstQuestionOfQuestionnaire(UUID questionnaireId) {
        Questionnaire qnr = getQuestionnaire(questionnaireId);
        List<Question> list = questionRepository.findByQuestionnaireOrderByDisplayOrderAsc(qnr);
        if (list.isEmpty()) {
            throw new RuntimeException("No questions for questionnaire: " + questionnaireId);
        }
        return list.get(0);
    }

    public Question getQuestionById(UUID id) {
        return questionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Question not found: " + id));
    }

    public Answer getAnswerById(UUID id) {
        return answerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Answer not found: " + id));
    }

    public List<Answer> getAnswersForQuestion(Question q) {
        return answerRepository.findByQuestion(q);
    }
}
