package uk.ac.cf.spring.wbs.wbs_groupproject_team9.resultPDF;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ResultPdfController.class)
@AutoConfigureMockMvc(addFilters = false)
class ResultPdfControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ResultPdfService resultPdfService;

    @Test
    void downloadResultPdf_returnsPdfResponse() throws Exception {
        UUID runId = UUID.randomUUID();
        byte[] pdfBytes = "dummy-pdf-content".getBytes();

        when(resultPdfService.generateResultPdf(runId)).thenReturn(pdfBytes);

        mockMvc.perform(get("/questionnaire/result/pdf")
                        .param("referenceResultId", runId.toString()))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", MediaType.APPLICATION_PDF_VALUE))
                .andExpect(header().string("Content-Disposition",
                        org.hamcrest.Matchers.containsString("attachment")))
                .andExpect(content().bytes(pdfBytes));

        verify(resultPdfService).generateResultPdf(runId);
    }
}
