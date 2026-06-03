package net.example.untext.dto;

public record ExtractionResponse(
        String filename,
        String contentType,
        String text,
        int charCount
) {}
