package net.example.untext.service;

import com.github.pemistahl.lingua.api.Language;
import com.github.pemistahl.lingua.api.LanguageDetector;
import net.example.untext.config.LanguageProperties;
import net.example.untext.dto.LanguageResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import org.mockito.ArgumentCaptor;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LanguageDetectionServiceTest {

    @Mock
    private LanguageDetector languageDetector;

    private LanguageDetectionService service;

    @BeforeEach
    void setUp() {
        service = new LanguageDetectionService(languageDetector, new LanguageProperties(1000));
    }

    @Test
    void detect_englishText_returnsEnglishCodesAndName() {
        when(languageDetector.detectLanguageOf(any())).thenReturn(Language.ENGLISH);

        LanguageResponse response = service.detect("Hello World, this is English text.");

        assertThat(response.isoCode639_1()).isEqualTo("en");
        assertThat(response.isoCode639_3()).isEqualTo("eng");
        assertThat(response.language()).isEqualTo("English");
    }

    @Test
    void detect_germanText_returnsGermanCodesAndName() {
        when(languageDetector.detectLanguageOf(any())).thenReturn(Language.GERMAN);

        LanguageResponse response = service.detect("Hallo Welt");

        assertThat(response.isoCode639_1()).isEqualTo("de");
        assertThat(response.isoCode639_3()).isEqualTo("deu");
        assertThat(response.language()).isEqualTo("German");
    }

    @Test
    void detect_russianText_returnsRussianCodesAndName() {
        when(languageDetector.detectLanguageOf(any())).thenReturn(Language.RUSSIAN);

        LanguageResponse response = service.detect("Привет, мир");

        assertThat(response.isoCode639_1()).isEqualTo("ru");
        assertThat(response.isoCode639_3()).isEqualTo("rus");
        assertThat(response.language()).isEqualTo("Russian");
    }

    @Test
    void detect_longText_truncatesTo1000CharsBeforeDetection() {
        when(languageDetector.detectLanguageOf(any())).thenReturn(Language.ENGLISH);
        String longText = "a".repeat(5000);

        service.detect(longText);

        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(languageDetector).detectLanguageOf(captor.capture());
        assertThat(captor.getValue()).hasSize(1000);
    }

    @Test
    void detect_unknownLanguage_returnsNullCodesAndUnknownName() {
        when(languageDetector.detectLanguageOf(any())).thenReturn(Language.UNKNOWN);

        LanguageResponse response = service.detect("???");

        assertThat(response.isoCode639_1()).isNull();
        assertThat(response.isoCode639_3()).isNull();
        assertThat(response.language()).isEqualTo("Unknown");
    }

    @Test
    void detect_emptyText_returnsAllNullsWithoutCallingDetector() {
        LanguageResponse response = service.detect("");

        assertThat(response.isoCode639_1()).isNull();
        assertThat(response.isoCode639_3()).isNull();
        assertThat(response.language()).isNull();
        verifyNoInteractions(languageDetector);
    }

    @Test
    void detect_blankText_returnsAllNullsWithoutCallingDetector() {
        LanguageResponse response = service.detect("   ");

        assertThat(response.isoCode639_1()).isNull();
        assertThat(response.isoCode639_3()).isNull();
        assertThat(response.language()).isNull();
        verifyNoInteractions(languageDetector);
    }

    @Test
    void detect_nullText_returnsAllNullsWithoutCallingDetector() {
        LanguageResponse response = service.detect(null);

        assertThat(response.isoCode639_1()).isNull();
        assertThat(response.isoCode639_3()).isNull();
        assertThat(response.language()).isNull();
        verifyNoInteractions(languageDetector);
    }
}
