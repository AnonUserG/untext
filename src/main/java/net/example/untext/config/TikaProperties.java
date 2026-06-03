package net.example.untext.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "extractor.tika")
public record TikaProperties(
        String baseUrl,
        Duration connectTimeout,
        Duration readTimeout
) {}
