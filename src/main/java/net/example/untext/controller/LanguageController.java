package net.example.untext.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.example.untext.dto.LanguageResponse;
import net.example.untext.service.LanguageDetectionService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Slf4j
public class LanguageController {

    private final LanguageDetectionService languageDetectionService;

    @PostMapping(value = "/detect", consumes = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<LanguageResponse> detectFromText(@RequestBody(required = false) String text) {
        log.debug("POST /api/v1/detect — textLength={}", text != null ? text.length() : 0);
        LanguageResponse response = languageDetectionService.detect(text);
        log.trace("Responding 200: lang={}", response.isoCode639_1());
        return ResponseEntity.ok(response);
    }
}
