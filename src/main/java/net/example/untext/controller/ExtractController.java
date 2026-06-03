package net.example.untext.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.example.untext.dto.ExtractionResponse;
import net.example.untext.dto.LanguageResponse;
import net.example.untext.exception.EmptyFileException;
import net.example.untext.exception.NoTextExtractedException;
import net.example.untext.service.LanguageDetectionService;
import net.example.untext.service.TikaExtractionService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Slf4j
public class ExtractController {

    private final TikaExtractionService extractionService;
    private final LanguageDetectionService languageDetectionService;

    @PostMapping(value = "/extract", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ExtractionResponse> extract(@RequestPart("file") MultipartFile file) throws IOException {
        log.debug("POST /api/v1/extract — filename='{}', declaredContentType='{}', size={} bytes",
                file.getOriginalFilename(), file.getContentType(), file.getSize());

        if (file.isEmpty()) {
            log.trace("Rejecting empty file: '{}'", file.getOriginalFilename());
            throw new EmptyFileException("File is empty or missing");
        }

        String contentType = resolveContentType(file.getContentType());
        ExtractionResponse extraction = extractionService.extract(
                file.getOriginalFilename(), contentType, file.getBytes());

        if (extraction.text().isEmpty()) {
            throw new NoTextExtractedException("No text could be extracted from the file");
        }

        LanguageResponse lang = languageDetectionService.detect(extraction.text());
        ExtractionResponse response = new ExtractionResponse(
                extraction.filename(), extraction.contentType(), extraction.text(), extraction.charCount(),
                lang.isoCode639_1(), lang.isoCode639_3(), lang.language());

        log.trace("Responding 200: filename='{}', charCount={}, lang={}",
                response.filename(), response.charCount(), response.isoCode639_1());
        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/extract/detect", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<LanguageResponse> detectFromFile(@RequestPart("file") MultipartFile file) throws IOException {
        log.debug("POST /api/v1/extract/detect — filename='{}', size={} bytes",
                file.getOriginalFilename(), file.getSize());

        if (file.isEmpty()) {
            throw new EmptyFileException("File is empty or missing");
        }

        String contentType = resolveContentType(file.getContentType());
        ExtractionResponse extraction = extractionService.extract(
                file.getOriginalFilename(), contentType, file.getBytes());

        if (extraction.text().isEmpty()) {
            throw new NoTextExtractedException("No text could be extracted from the file");
        }

        LanguageResponse lang = languageDetectionService.detect(extraction.text());
        log.trace("Responding 200: filename='{}', lang={}", file.getOriginalFilename(), lang.isoCode639_1());
        return ResponseEntity.ok(lang);
    }

    private String resolveContentType(String declared) {
        return (declared == null || declared.isBlank()) ? "application/octet-stream" : declared;
    }
}
