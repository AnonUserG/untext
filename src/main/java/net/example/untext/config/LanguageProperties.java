package net.example.untext.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "extractor.language")
public record LanguageProperties(int sampleSize) {}
