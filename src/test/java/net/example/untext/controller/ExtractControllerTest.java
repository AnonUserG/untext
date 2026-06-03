package net.example.untext.controller;

import net.example.untext.dto.ExtractionResponse;
import net.example.untext.exception.GlobalExceptionHandler;
import net.example.untext.exception.TikaTimeoutException;
import net.example.untext.exception.TikaUnavailableException;
import net.example.untext.service.TikaExtractionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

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

    @Test
    void extract_validFile_returns200WithJson() throws Exception {
        ExtractionResponse response = new ExtractionResponse("doc.pdf", "application/pdf", "Extracted text", 14);
        when(extractionService.extract(any(), any(), any())).thenReturn(response);

        MockMultipartFile file = new MockMultipartFile(
                "file", "doc.pdf", "application/pdf", "pdf-content".getBytes());

        mockMvc.perform(multipart("/api/v1/extract").file(file))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.filename").value("doc.pdf"))
                .andExpect(jsonPath("$.contentType").value("application/pdf"))
                .andExpect(jsonPath("$.text").value("Extracted text"))
                .andExpect(jsonPath("$.charCount").value(14));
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
                .thenThrow(new TikaTimeoutException("Timed out",
                        new java.net.SocketTimeoutException()));

        MockMultipartFile file = new MockMultipartFile(
                "file", "doc.txt", "text/plain", "content".getBytes());

        mockMvc.perform(multipart("/api/v1/extract").file(file))
                .andExpect(status().isGatewayTimeout())
                .andExpect(jsonPath("$.status").value(504));
    }
}
