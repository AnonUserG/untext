package net.example.untext.service;

import com.github.pemistahl.lingua.api.Language;
import com.github.pemistahl.lingua.api.LanguageDetector;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.example.untext.config.LanguageProperties;
import net.example.untext.dto.LanguageResponse;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class LanguageDetectionService {

    private final LanguageDetector languageDetector;
    private final LanguageProperties languageProperties;

    public LanguageResponse detect(String text) {
        if (text == null || text.isBlank()) {
            return new LanguageResponse(null, null, null);
        }
        String sample = text.length() > languageProperties.sampleSize()
                ? text.substring(0, languageProperties.sampleSize())
                : text;
        log.debug("Detecting language, textLength={}, sampleLength={}", text.length(), sample.length());
        Language language = languageDetector.detectLanguageOf(sample);
        log.debug("Detected language: {}", language);
        if (language == Language.UNKNOWN) {
            return new LanguageResponse(null, null, "Unknown");
        }
        var iso1 = language.getIsoCode639_1();
        String enumName = language.name(); // "RUSSIAN"
        String langName = enumName.substring(0, 1) + enumName.substring(1).toLowerCase(); // "Russian"
        return new LanguageResponse(
                iso1 != null ? iso1.name().toLowerCase() : null,
                language.getIsoCode639_3().name().toLowerCase(),
                langName
        );
    }
}
