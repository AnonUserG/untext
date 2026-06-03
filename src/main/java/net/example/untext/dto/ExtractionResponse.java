package net.example.untext.dto;

public record ExtractionResponse(
        String filename,
        String contentType,
        String text,
        int charCount,
        String isoCode639_1,
        String isoCode639_3,
        String language
) {}
