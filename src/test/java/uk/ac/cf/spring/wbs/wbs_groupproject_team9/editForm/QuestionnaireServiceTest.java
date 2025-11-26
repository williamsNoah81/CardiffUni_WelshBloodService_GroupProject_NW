package uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm;

import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.dto.QuestionnaireDTO;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Category;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Questionnaire;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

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

    // checks that saving an existing questionnaire clears answer links
    @Test
    public void shouldClearAnswerLinksWhenSavingExistingQuestionnaire() {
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
}
