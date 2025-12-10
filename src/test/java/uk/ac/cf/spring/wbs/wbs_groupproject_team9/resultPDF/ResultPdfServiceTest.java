package uk.ac.cf.spring.wbs.wbs_groupproject_team9.resultPDF;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.editForm.entity.Questionnaire;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.QuestionnaireRunService;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.model.Outcome;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.model.ReferenceResult;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.repository.ReferenceResultRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResultPdfServiceTest {

    @Test
    void generateResultPdf_returnsNonEmptyPdfBytes() {
        ReferenceResultRepository referenceResultRepository = mock(ReferenceResultRepository.class);
        QuestionnaireRunService runService = mock(QuestionnaireRunService.class);

        ResultPdfService service = new ResultPdfService(referenceResultRepository, runService);

        UUID runId = UUID.randomUUID();

        // Prepare ReferenceResult with Questionnaire
        Questionnaire questionnaire = new Questionnaire();
        questionnaire.setId(UUID.randomUUID());
        questionnaire.setName("ABO Check");

        ReferenceResult ref = new ReferenceResult();
        ref.setId(runId);
        ref.setQuestionnaire(questionnaire);
        ref.setReferenceCode("STM001");
        ref.setOutcomeCode("END");

        when(referenceResultRepository.findById(runId)).thenReturn(Optional.of(ref));

        // Prepare ResultView from QuestionnaireRunService
        Outcome outcome = new Outcome();
        outcome.setCode("END");
        outcome.setLabel("Process Complete");
        outcome.setDescriptions("The process has ended successfully.");

        QuestionnaireRunService.AnswerRow row =
                new QuestionnaireRunService.AnswerRow("Do you have a valid ABO?", "Yes");

        QuestionnaireRunService.ResultView resultView =
                new QuestionnaireRunService.ResultView(outcome, List.of(row));

        when(runService.buildResultView(ref)).thenReturn(resultView);

        byte[] pdfBytes = service.generateResultPdf(runId);

        assertNotNull(pdfBytes);
        assertTrue(pdfBytes.length > 0, "PDF bytes should not be empty");

        verify(referenceResultRepository).findById(runId);
        verify(runService).buildResultView(ref);
    }

    @Test
    void generateResultPdf_throwsIfRunNotFound() {
        ReferenceResultRepository referenceResultRepository = mock(ReferenceResultRepository.class);
        QuestionnaireRunService runService = mock(QuestionnaireRunService.class);

        ResultPdfService service = new ResultPdfService(referenceResultRepository, runService);

        UUID runId = UUID.randomUUID();
        when(referenceResultRepository.findById(runId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> service.generateResultPdf(runId));

        verify(referenceResultRepository).findById(runId);
        verifyNoInteractions(runService);
    }
}
