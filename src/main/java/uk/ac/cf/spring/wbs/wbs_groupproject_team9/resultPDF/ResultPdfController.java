package uk.ac.cf.spring.wbs.wbs_groupproject_team9.resultPDF;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.UUID;

@Controller
public class ResultPdfController {

    private final ResultPdfService resultPdfService;

    public ResultPdfController(ResultPdfService resultPdfService) {
        this.resultPdfService = resultPdfService;
    }

    @GetMapping(value = "/questionnaire/result/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> downloadResultPdf(
            @RequestParam("referenceResultId") UUID referenceResultId) {

        byte[] pdfBytes = resultPdfService.generateResultPdf(referenceResultId);

        String filename = "questionnaire-result-" + referenceResultId + ".pdf";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentLength(pdfBytes.length);
        headers.setContentDispositionFormData("attachment", filename);

        return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
    }
}
