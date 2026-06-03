package net.example.untext.controller;

import net.example.untext.dto.LanguageResponse;
import net.example.untext.exception.GlobalExceptionHandler;
import net.example.untext.service.LanguageDetectionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {LanguageController.class, GlobalExceptionHandler.class})
class LanguageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LanguageDetectionService languageDetectionService;

    @Test
    void detectFromText_englishText_returnsEnglishCodes() throws Exception {
        when(languageDetectionService.detect(any())).thenReturn(new LanguageResponse("en", "eng", "English"));

        mockMvc.perform(post("/api/v1/detect")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("Hello World, this is English text."))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.isoCode639_1").value("en"))
                .andExpect(jsonPath("$.isoCode639_3").value("eng"))
                .andExpect(jsonPath("$.language").value("English"));
    }

    @Test
    void detectFromText_germanText_returnsGermanCodes() throws Exception {
        when(languageDetectionService.detect(any())).thenReturn(new LanguageResponse("de", "deu", "German"));

        mockMvc.perform(post("/api/v1/detect")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("Hallo Welt, dies ist ein deutscher Text."))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isoCode639_1").value("de"))
                .andExpect(jsonPath("$.isoCode639_3").value("deu"))
                .andExpect(jsonPath("$.language").value("German"));
    }

    @Test
    void detectFromText_unknownLanguage_returnsNullCodesAndUnknownName() throws Exception {
        when(languageDetectionService.detect(any())).thenReturn(new LanguageResponse(null, null, "Unknown"));

        mockMvc.perform(post("/api/v1/detect")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("???"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isoCode639_1", nullValue()))
                .andExpect(jsonPath("$.isoCode639_3", nullValue()))
                .andExpect(jsonPath("$.language").value("Unknown"));
    }

    @Test
    void detectFromText_emptyBody_returnsNullCodes() throws Exception {
        when(languageDetectionService.detect(any())).thenReturn(new LanguageResponse(null, null, null));

        mockMvc.perform(post("/api/v1/detect")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content(""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isoCode639_1", nullValue()))
                .andExpect(jsonPath("$.isoCode639_3", nullValue()));
    }
}
