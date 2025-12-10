package uk.ac.cf.spring.wbs.wbs_groupproject_team9.resultPDF;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.stereotype.Service;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.QuestionnaireRunService;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.model.ReferenceResult;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.model.Outcome;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.questionnaire.repository.ReferenceResultRepository;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class ResultPdfService {

    private final ReferenceResultRepository referenceResultRepository;
    private final QuestionnaireRunService runService;

    public ResultPdfService(
            ReferenceResultRepository referenceResultRepository,
            QuestionnaireRunService runService
    ) {
        this.referenceResultRepository = referenceResultRepository;
        this.runService = runService;
    }

    public byte[] generateResultPdf(UUID referenceResultId) {

        ReferenceResult ref = referenceResultRepository.findById(referenceResultId)
                .orElseThrow(() -> new IllegalArgumentException("Run not found: " + referenceResultId));

        var resultView = runService.buildResultView(ref);
        Outcome outcome = resultView.outcome();
        var rows = resultView.answerRows();

        try (PDDocument document = new PDDocument()) {

            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            try (PDPageContentStream content = new PDPageContentStream(document, page)) {

                float margin = 50;
                float y = page.getMediaBox().getHeight() - margin;
                float lineSpacing = 16;

                // TITLE
                content.beginText();
                content.setFont(PDType1Font.HELVETICA_BOLD, 18);
                content.newLineAtOffset(margin, y);
                content.showText("Questionnaire Result");
                content.endText();
                y -= 2 * lineSpacing;

                // BASIC INFO
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

                String createdAt = ref.getCreatedAt() != null
                        ? ref.getCreatedAt().format(formatter)
                        : "N/A";

                writeLine(content, margin, y, "Questionnaire: " + safe(ref.getQuestionnaire().getName()));
                y -= lineSpacing;

                writeLine(content, margin, y, "Reference Code: " + safe(ref.getReferenceCode()));
                y -= lineSpacing;

                writeLine(content, margin, y, "Completed at: " + createdAt);
                y -= 2 * lineSpacing;

                // OUTCOME
                if (outcome != null) {
                    writeLine(content, margin, y,
                            "Outcome: " + outcome.getCode() + " - " + safe(outcome.getLabel()));
                    y -= lineSpacing;

                    if (outcome.getDescriptions() != null) {
                        writeLine(content, margin, y, "Details: " + safe(outcome.getDescriptions()));
                        y -= 2 * lineSpacing;
                    }
                }

                // ANSWERED QUESTIONS
                writeLine(content, margin, y, "Answered Questions:");
                y -= lineSpacing;

                for (var row : rows) {
                    writeLine(content, margin, y, "Q: " + safe(row.questionText()));
                    y -= lineSpacing;

                    writeLine(content, margin + 15, y, "A: " + safe(row.answerText()));
                    y -= lineSpacing;
                }
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            document.save(out);
            return out.toByteArray();

        } catch (IOException e) {
            throw new RuntimeException("Failed to generate PDF", e);
        }
    }

    private void writeLine(PDPageContentStream content, float x, float y, String text) throws IOException {
        content.beginText();
        content.setFont(PDType1Font.HELVETICA, 12);
        content.newLineAtOffset(x, y);
        content.showText(text);
        content.endText();
    }

    private String safe(String text) {
        return (text == null) ? "" : text.replace("\n", " ");
    }
}