package uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm;

//import jakarta.transaction.Transactional;
import org.springframework.transaction.annotation.Transactional; // CHANGE: different transactional imported
import org.springframework.transaction.annotation.Isolation;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Answer;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Category;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Question;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Questionnaire;
import org.springframework.stereotype.Service;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.dto.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.time.LocalDateTime;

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
            List<QuestionDTO> questionDTOs = entity.getQuestions().stream()
                    .filter(Objects::nonNull)
                    .map(q -> {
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

    // For deleting a questionnaire from the db
    @Transactional
    public void deleteQuestionnaireAndCategory(String categoryName) {
        // Get the questionnaire for this category
        Optional<Questionnaire> questionnaireOpt = questionnaireRepository.findByCategoryName(categoryName);

        //  Get the category
        Optional<Category> categoryOpt = categoryRepository.findByName(categoryName);

        if (questionnaireOpt.isPresent()) {
            Questionnaire questionnaire = questionnaireOpt.get();

            // Remove the answers
            if (questionnaire.getId() != null) {
                questionnaireRepository.clearAnswerLinks(questionnaire.getId());
            }

            // Delete the questionnaire
            questionnaireRepository.delete(questionnaire);
        }

        // Delete the Category
        if (categoryOpt.isPresent()) {
            categoryRepository.delete(categoryOpt.get());
        }
    }

    // For saving changes to a questionnaire
    @Transactional(isolation = Isolation.SERIALIZABLE) // CHANGE: added serializable so that only one happens at a time
    public void saveQuestionnaire(QuestionnaireDTO dto) {

        // Check if the category already exists
        if (dto.isNewCategory() && categoryRepository.findByName(dto.getCategoryName()).isPresent()) {
            throw new IllegalArgumentException("A category with this name already exists.");
        }
        // Find or create new questionnaire
        Questionnaire questionnaire = questionnaireRepository.findByCategoryName(dto.getCategoryName())
                .orElse(new Questionnaire());

        questionnaire.setName(dto.getName());
        questionnaire.setStartStatement(dto.getStartStatement());

        // Set the latest update time
        questionnaire.setLastUpdated(LocalDateTime.now());

        // Link category to questionnaire
        Category category = categoryRepository.findByName(dto.getCategoryName())
                .orElseGet(() -> {
                    Category newCat = new Category();
                    newCat.setName(dto.getCategoryName());
                    return categoryRepository.save(newCat);
                });
        questionnaire.setCategory(category);

        // Reset questions so old ones are deleted
        if (questionnaire.getQuestions() == null) {
            questionnaire.setQuestions(new ArrayList<>());
        } else {
            // Clear answer links before removing question to avoid foreign key problems
            if (questionnaire.getId() != null) {
                questionnaireRepository.clearAnswerLinks(questionnaire.getId());
            }
            questionnaire.getQuestions().clear();
        }

        // Build new questions and answers from DTO
        if (dto.getQuestions() != null) {
            for (QuestionDTO qDto : dto.getQuestions()) {
                Question question = new Question();
                // Keep existing ID
                question.setId(qDto.getId());
                question.setQuestionText(qDto.getQuestionText());
                question.setQuestionInfo(qDto.getQuestionInfo());
                question.setQuestionnaire(questionnaire);

                List<Answer> answers = new ArrayList<>();
                if (qDto.getAnswers() != null) {
                    for (AnswerDTO aDto : qDto.getAnswers()) {
                        Answer answer = new Answer();
                        answer.setId(aDto.getId());
                        answer.setAnswerText(aDto.getAnswerText());
                        answer.setQuestion(question);
                        // Set outcome code if it is END or RCI
                        if ("END".equals(aDto.getNextQuestionRef()) || "RCI".equals(aDto.getNextQuestionRef())) {
                            answer.setOutcomeCode(aDto.getNextQuestionRef());
                        }
                        answers.add(answer);
                    }
                }
                question.setAnswers(answers);
                questionnaire.getQuestions().add(question);
            }
        }

        // Save once the UUID is made
        Questionnaire savedQ = questionnaireRepository.save(questionnaire);

        // Link answers to the next question
        List<Question> savedQuestions = savedQ.getQuestions();

        for (int i = 0; i < savedQuestions.size(); i++) {
            Question qEntity = savedQuestions.get(i);
            QuestionDTO qDto = dto.getQuestions().get(i);

            if (qEntity.getAnswers() != null && qDto.getAnswers() != null) {
                for (int j = 0; j < qEntity.getAnswers().size(); j++) {
                    Answer aEntity = qEntity.getAnswers().get(j);
                    AnswerDTO aDto = qDto.getAnswers().get(j);

                    String ref = aDto.getNextQuestionRef();

                    if (ref != null && !ref.isEmpty()) {
                        if (ref.equals("next")) {
                            // Link to next question
                            if (i + 1 < savedQuestions.size()) {
                                aEntity.setNextQuestionId(savedQuestions.get(i + 1).getId());
                            }
                        } else if (isNumeric(ref)) {
                            // Link to specific questio index
                            int targetIndex = Integer.parseInt(ref) - 1;
                            if (targetIndex >= 0 && targetIndex < savedQuestions.size()) {
                                aEntity.setNextQuestionId(savedQuestions.get(targetIndex).getId());
                            }
                        }
                    }
                }
            }
        }
        questionnaireRepository.save(savedQ);
    }
    private boolean isNumeric(String str) {
        return str != null && str.matches("-?\\d+");
    }
}