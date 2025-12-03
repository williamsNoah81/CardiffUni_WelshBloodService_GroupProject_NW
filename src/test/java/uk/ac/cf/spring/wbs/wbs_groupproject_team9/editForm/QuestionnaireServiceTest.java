package uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm;

import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.dto.QuestionnaireDTO;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Answer;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Category;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Question;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Questionnaire;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class QuestionnaireServiceTest {

    @Mock
    private QuestionnaireRepository questionnaireRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private QuestionnaireService questionnaireService;

    // Pass, Save new category
    @Test
    public void NewQuestionnaireValidData() {
        // Create form with a new category that doesnt exist
        String newCategoryName = "New Category";
        QuestionnaireDTO form = new QuestionnaireDTO();
        form.setCategoryName(newCategoryName);
        form.setName("New Quiz");
        form.setQuestions(new ArrayList<>());

        when(categoryRepository.findByName(newCategoryName)).thenReturn(Optional.empty());
        when(questionnaireRepository.findByCategoryName(newCategoryName)).thenReturn(Optional.empty());

        // Save a new category
        Category savedCategory = new Category();
        savedCategory.setName(newCategoryName);
        when(categoryRepository.save(any(Category.class))).thenReturn(savedCategory);

        // Save the new questionnaire
        Questionnaire savedForm = new Questionnaire();
        savedForm.setQuestions(new ArrayList<>());
        when(questionnaireRepository.save(any(Questionnaire.class))).thenReturn(savedForm);

        // Run the method to save the category
        questionnaireService.saveQuestionnaire(form);

        // Check that the category was saved
        verify(categoryRepository).save(argThat(category -> category.getName().equals(newCategoryName)));
    }

    // Pass, Return all categories
    @Test
    public void getAllCategories() {
        when(categoryRepository.findAll()).thenReturn(List.of(new Category(), new Category()));
        List<Category> categories = questionnaireService.getAllCategories();
        assertEquals(2, categories.size());
    }

    // Pass, Return questionnaire using category
    @Test
    public void getQuestionnaireByCategory() {
        String catName = "Test category";
        Questionnaire entity = new Questionnaire();
        entity.setId(UUID.randomUUID());
        entity.setName("New title");
        Category cat = new Category();
        cat.setName(catName);
        entity.setCategory(cat);

        Question q1 = new Question();
        q1.setId(UUID.randomUUID());
        q1.setQuestionText("Test Q1");

        Answer a1 = new Answer();
        a1.setId(UUID.randomUUID());
        a1.setAnswerText("yes");
        a1.setOutcomeCode("END");
        q1.setAnswers(List.of(a1));
        entity.setQuestions(List.of(q1));

        when(questionnaireRepository.findByCategoryName(catName)).thenReturn(Optional.of(entity));

        QuestionnaireDTO result = questionnaireService.getQuestionnaireByCategory(catName);

        assertNotNull(result);
        assertEquals("New title", result.getName());
        assertEquals(catName, result.getCategoryName());
        assertEquals(1, result.getQuestions().size());
        assertEquals("END", result.getQuestions().get(0).getAnswers().get(0).getOutcomeCode());
    }

    // Fail, get questionnaire that doesnt exist
    @Test
    public void getQuestionnaireByCategoryNotFound() {
        when(questionnaireRepository.findByCategoryName("Unknown")).thenReturn(Optional.empty());
        assertNull(questionnaireService.getQuestionnaireByCategory("Unknown"));
    }

    // Check updating a existing questionnaire
    @Test
    public void UpdateQuestionnaireValidData() {
        // create simple test data
        String categoryName = "Test Category";
        UUID existingId = UUID.randomUUID();
        QuestionnaireDTO form = new QuestionnaireDTO();
        form.setCategoryName(categoryName);
        form.setName("Updated Name");
        form.setQuestions(new ArrayList<>());
        Questionnaire existingForm = new Questionnaire();
        existingForm.setId(existingId);
        existingForm.setQuestions(new ArrayList<>());
        Category category = new Category();
        category.setName(categoryName);

        // mock repo calls
        when(questionnaireRepository.findByCategoryName(categoryName)).thenReturn(Optional.of(existingForm));
        when(categoryRepository.findByName(categoryName)).thenReturn(Optional.of(category));
        when(questionnaireRepository.save(any(Questionnaire.class))).thenReturn(existingForm);

        // run the method
        questionnaireService.saveQuestionnaire(form);

        // check that links were cleared
        verify(questionnaireRepository, times(1)).clearAnswerLinks(existingId);
        // check save was called
        verify(questionnaireRepository, atLeastOnce()).save(any(Questionnaire.class));
    }

    // Delete questionnaire and category successfully
    @Test
    public void deleteQuestionnaireAndCategory() {
        String catName = "To Delete";
        Questionnaire q = new Questionnaire();
        q.setId(UUID.randomUUID());
        Category c = new Category();

        when(questionnaireRepository.findByCategoryName(catName)).thenReturn(Optional.of(q));
        when(categoryRepository.findByName(catName)).thenReturn(Optional.of(c));
        questionnaireService.deleteQuestionnaireAndCategory(catName);
        verify(questionnaireRepository).clearAnswerLinks(q.getId());
        verify(questionnaireRepository).delete(q);
        verify(categoryRepository).delete(c);
    }

    // Fail to save questionnaire when category name already exists
    @Test
    public void saveQuestionnaireThatHasSameName() {
        QuestionnaireDTO dto = new QuestionnaireDTO();
        dto.setCategoryName("Existing Category");
        dto.setNewCategory(true);

        when(categoryRepository.findByName("Existing Category")).thenReturn(Optional.of(new Category()));

        assertThrows(IllegalArgumentException.class, () -> questionnaireService.saveQuestionnaire(dto));
    }

}
