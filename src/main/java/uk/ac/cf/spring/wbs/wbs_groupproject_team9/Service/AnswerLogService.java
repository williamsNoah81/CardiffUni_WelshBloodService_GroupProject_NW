package uk.ac.cf.spring.wbs.wbs_groupproject_team9.Service;

import uk.ac.cf.spring.wbs.wbs_groupproject_team9.Repository.AnswerLogRepository;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.model.Answer;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.model.AnswerLog;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.model.Question;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.model.Questionnaire;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class AnswerLogService {

    private final AnswerLogRepository answerLogRepository;

    public AnswerLogService(AnswerLogRepository answerLogRepository) {
        this.answerLogRepository = answerLogRepository;
    }

    public List<AnswerLog> getLogs(String sessionKey, Questionnaire questionnaire) {
        return answerLogRepository.findBySessionKeyAndQuestionnaireOrderByAnsweredAtAsc(sessionKey, questionnaire);
    }

    /**
     * Save or update the answer for a given (sessionKey, questionnaire, question).
     * We make sure only one AnswerLog per question in a session.
     */
    public AnswerLog saveOrUpdate(
            String sessionKey,
            Questionnaire questionnaire,
            Question question,
            Answer answer) {

        Optional<AnswerLog> existingOpt =
                answerLogRepository.findBySessionKeyAndQuestionnaireAndQuestion(sessionKey, questionnaire, question);

        AnswerLog log;
        if (existingOpt.isPresent()) {
            log = existingOpt.get();
            log.setAnswer(answer);
            log.setAnsweredAt(LocalDateTime.now());
        } else {
            log = new AnswerLog();
            log.setId(UUID.randomUUID());
            log.setSessionKey(sessionKey);
            log.setQuestionnaire(questionnaire);
            log.setQuestion(question);
            log.setAnswer(answer);
            log.setAnsweredAt(LocalDateTime.now());
        }
        return answerLogRepository.save(log);
    }

    public void delete(AnswerLog log) {
        answerLogRepository.delete(log);
    }
}
