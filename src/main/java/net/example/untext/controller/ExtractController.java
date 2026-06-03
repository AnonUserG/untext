package net.example.untext.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.example.untext.dto.ExtractionResponse;
import net.example.untext.exception.EmptyFileException;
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

    @PostMapping(value = "/extract", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ExtractionResponse> extract(@RequestPart("file") MultipartFile file) throws IOException {
        log.debug("POST /api/v1/extract — filename='{}', declaredContentType='{}', size={} bytes",
                file.getOriginalFilename(), file.getContentType(), file.getSize());

        if (file.isEmpty()) {
            log.trace("Rejecting empty file: '{}'", file.getOriginalFilename());
            throw new EmptyFileException("File is empty or missing");
        }

        String contentType = file.getContentType();
        if (contentType == null || contentType.isBlank()) {
            contentType = "application/octet-stream";
            log.trace("Content-Type missing, falling back to '{}'", contentType);
        }

        ExtractionResponse response = extractionService.extract(
                file.getOriginalFilename(), contentType, file.getBytes());

        log.trace("Responding 200: filename='{}', charCount={}", response.filename(), response.charCount());
        return ResponseEntity.ok(response);
    }
}
