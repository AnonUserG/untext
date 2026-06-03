package net.example.untext.controller;

import net.example.untext.dto.ExtractionResponse;
import net.example.untext.dto.LanguageResponse;
import net.example.untext.exception.GlobalExceptionHandler;
import net.example.untext.exception.NoTextExtractedException;
import net.example.untext.exception.TikaTimeoutException;
import net.example.untext.exception.TikaUnavailableException;
import net.example.untext.service.LanguageDetectionService;
import net.example.untext.service.TikaExtractionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {ExtractController.class, GlobalExceptionHandler.class})
class ExtractControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TikaExtractionService extractionService;

    @MockitoBean
    private LanguageDetectionService languageDetectionService;

    @Test
    void extract_validFile_returns200WithTextAndLanguage() throws Exception {
        ExtractionResponse tikaResult = new ExtractionResponse("doc.pdf", "application/pdf", "Extracted text", 14, null, null, null);
        when(extractionService.extract(any(), any(), any())).thenReturn(tikaResult);
        when(languageDetectionService.detect(any())).thenReturn(new LanguageResponse("en", "eng", "English"));

        MockMultipartFile file = new MockMultipartFile(
                "file", "doc.pdf", "application/pdf", "pdf-content".getBytes());

        mockMvc.perform(multipart("/api/v1/extract").file(file))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.filename").value("doc.pdf"))
                .andExpect(jsonPath("$.contentType").value("application/pdf"))
                .andExpect(jsonPath("$.text").value("Extracted text"))
                .andExpect(jsonPath("$.charCount").value(14))
                .andExpect(jsonPath("$.isoCode639_1").value("en"))
                .andExpect(jsonPath("$.isoCode639_3").value("eng"))
                .andExpect(jsonPath("$.language").value("English"));
    }

    @Test
    void extract_unknownLanguage_returnsNullCodesAndUnknownName() throws Exception {
        ExtractionResponse tikaResult = new ExtractionResponse("doc.txt", "text/plain", "???", 3, null, null, null);
        when(extractionService.extract(any(), any(), any())).thenReturn(tikaResult);
        when(languageDetectionService.detect(any())).thenReturn(new LanguageResponse(null, null, "Unknown"));

        MockMultipartFile file = new MockMultipartFile(
                "file", "doc.txt", "text/plain", "???".getBytes());

        mockMvc.perform(multipart("/api/v1/extract").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isoCode639_1", nullValue()))
                .andExpect(jsonPath("$.isoCode639_3", nullValue()))
                .andExpect(jsonPath("$.language").value("Unknown"));
    }

    @Test
    void extract_emptyFile_returns400() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "empty.txt", "text/plain", new byte[0]);

        mockMvc.perform(multipart("/api/v1/extract").file(file))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void extract_missingFilePart_returns400() throws Exception {
        mockMvc.perform(multipart("/api/v1/extract"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void extract_tikaUnavailable_returns502() throws Exception {
        when(extractionService.extract(any(), any(), any()))
                .thenThrow(new TikaUnavailableException("Connection refused"));

        MockMultipartFile file = new MockMultipartFile(
                "file", "doc.txt", "text/plain", "content".getBytes());

        mockMvc.perform(multipart("/api/v1/extract").file(file))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.status").value(502));
    }

    @Test
    void extract_tikaTimeout_returns504() throws Exception {
        when(extractionService.extract(any(), any(), any()))
                .thenThrow(new TikaTimeoutException("Timed out", new java.net.SocketTimeoutException()));

        MockMultipartFile file = new MockMultipartFile(
                "file", "doc.txt", "text/plain", "content".getBytes());

        mockMvc.perform(multipart("/api/v1/extract").file(file))
                .andExpect(status().isGatewayTimeout())
                .andExpect(jsonPath("$.status").value(504));
    }

    @Test
    void extract_noTextExtracted_returns422() throws Exception {
        ExtractionResponse emptyResult = new ExtractionResponse("scan.pdf", "application/pdf", "", 0, null, null, null);
        when(extractionService.extract(any(), any(), any())).thenReturn(emptyResult);

        MockMultipartFile file = new MockMultipartFile(
                "file", "scan.pdf", "application/pdf", "pdf-bytes".getBytes());

        mockMvc.perform(multipart("/api/v1/extract").file(file))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422));
    }

    @Test
    void detectFromFile_noTextExtracted_returns422() throws Exception {
        ExtractionResponse emptyResult = new ExtractionResponse("scan.pdf", "application/pdf", "", 0, null, null, null);
        when(extractionService.extract(any(), any(), any())).thenReturn(emptyResult);

        MockMultipartFile file = new MockMultipartFile(
                "file", "scan.pdf", "application/pdf", "pdf-bytes".getBytes());

        mockMvc.perform(multipart("/api/v1/extract/detect").file(file))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422));
    }

    @Test
    void detectFromFile_validFile_returnsLanguageOnly() throws Exception {
        ExtractionResponse tikaResult = new ExtractionResponse("doc.pdf", "application/pdf", "Hello World", 11, null, null, null);
        when(extractionService.extract(any(), any(), any())).thenReturn(tikaResult);
        when(languageDetectionService.detect(any())).thenReturn(new LanguageResponse("en", "eng", "English"));

        MockMultipartFile file = new MockMultipartFile(
                "file", "doc.pdf", "application/pdf", "pdf-content".getBytes());

        mockMvc.perform(multipart("/api/v1/extract/detect").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isoCode639_1").value("en"))
                .andExpect(jsonPath("$.isoCode639_3").value("eng"))
                .andExpect(jsonPath("$.language").value("English"))
                .andExpect(jsonPath("$.text").doesNotExist())
                .andExpect(jsonPath("$.filename").doesNotExist())
                .andExpect(jsonPath("$.charCount").doesNotExist());
    }

    @Test
    void detectFromFile_emptyFile_returns400() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "empty.txt", "text/plain", new byte[0]);

        mockMvc.perform(multipart("/api/v1/extract/detect").file(file))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void detectFromFile_tikaUnavailable_returns502() throws Exception {
        when(extractionService.extract(any(), any(), any()))
                .thenThrow(new TikaUnavailableException("Connection refused"));

        MockMultipartFile file = new MockMultipartFile(
                "file", "doc.txt", "text/plain", "content".getBytes());

        mockMvc.perform(multipart("/api/v1/extract/detect").file(file))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.status").value(502));
    }
}
