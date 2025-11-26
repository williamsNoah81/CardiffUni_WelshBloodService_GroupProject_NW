package uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm;

import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Category;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Questionnaire;
import org.springframework.stereotype.Service;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.dto.*;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

// Gets questionnaire data and turns into DTO
@Service
public class QuestionnaireService {

    private final QuestionnaireRepository questionnaireRepository;
    private final CategoryRepository categoryRepository;

    // Gives access to the db
    public QuestionnaireService(QuestionnaireRepository questionnaireRepository, CategoryRepository categoryRepository) {
        this.questionnaireRepository = questionnaireRepository;
        this.categoryRepository = categoryRepository;
    }

    // Get questionnaire by category name
    public QuestionnaireDTO getQuestionnaireByCategory(String categoryName) {
        Optional<Questionnaire> questionnaireOpt = questionnaireRepository.findByCategoryName(categoryName);
        if (questionnaireOpt.isPresent()) {
            return mapToDTO(questionnaireOpt.get());
        }
        return null;
    }

    // Get all categories
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    // Turns entity to DTO
    private QuestionnaireDTO mapToDTO(Questionnaire entity) {
        QuestionnaireDTO dto = new QuestionnaireDTO();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setStartStatement(entity.getStartStatement());

        if (entity.getCategory() != null) {
            dto.setCategoryName(entity.getCategory().getName());
        }

        if (entity.getQuestions() != null) {
            List<QuestionDTO> questionDTOs = entity.getQuestions().stream().map(q -> {
                QuestionDTO qDto = new QuestionDTO();
                qDto.setId(q.getId());
                qDto.setQuestionText(q.getQuestionText());
                qDto.setQuestionInfo(q.getQuestionInfo());

                if (q.getAnswers() != null) {
                    List<AnswerDTO> answerDTOs = q.getAnswers().stream().map(a -> {
                        AnswerDTO aDto = new AnswerDTO();
                        aDto.setId(a.getId());
                        aDto.setAnswerText(a.getAnswerText());
                        aDto.setNextQuestionId(a.getNextQuestionId());
                        aDto.setOutcomeCode(a.getOutcomeCode());
                        return aDto;
                    }).collect(Collectors.toList());
                    qDto.setAnswers(answerDTOs);
                }
                return qDto;
            }).collect(Collectors.toList());
            dto.setQuestions(questionDTOs);
        }
        return dto;
    }
}