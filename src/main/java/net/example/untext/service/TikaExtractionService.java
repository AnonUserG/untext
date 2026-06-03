package net.example.untext.service;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.example.untext.client.TikaClient;
import net.example.untext.dto.ExtractionResponse;
import net.example.untext.exception.TikaTimeoutException;
import net.example.untext.exception.TikaUnavailableException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;

import java.net.SocketTimeoutException;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class TikaExtractionService {

    private final TikaClient tikaClient;
    private final MeterRegistry meterRegistry;

    public ExtractionResponse extract(String filename, String contentType, byte[] content) {
        log.info("Extracting text: file='{}', contentType='{}', size={} bytes",
                filename, contentType, content.length);

        long startNanos = System.nanoTime();
        try {
            log.trace("Calling Tika PUT /tika: contentType='{}'", contentType);
            String text = tikaClient.extractText(content, contentType);
            text = text != null ? text.strip() : "";

            long elapsedMs = (System.nanoTime() - startNanos) / 1_000_000;
            Timer.builder("tika.extract.duration")
                    .register(meterRegistry)
                    .record(System.nanoTime() - startNanos, TimeUnit.NANOSECONDS);

            log.info("Extraction complete: file='{}', charCount={}, elapsed={}ms", filename, text.length(), elapsedMs);
            log.debug("Extracted text preview: '{}'",
                    text.length() > 120 ? text.substring(0, 120) + "…" : text);
            return new ExtractionResponse(filename, contentType, text, text.length(), null, null, null);

        } catch (ResourceAccessException e) {
            meterRegistry.counter("tika.extract.errors", "reason", "connection").increment();
            if (e.getCause() instanceof SocketTimeoutException) {
                log.warn("Tika timed out for file='{}': {}", filename, e.getMessage());
                throw new TikaTimeoutException("Tika request timed out", e);
            }
            log.warn("Tika unreachable for file='{}': {}", filename, e.getMessage());
            throw new TikaUnavailableException("Tika service is unavailable", e);

        } catch (HttpStatusCodeException e) {
            meterRegistry.counter("tika.extract.errors", "reason", "http_error").increment();
            log.warn("Tika returned HTTP {} for file='{}'", e.getStatusCode(), filename);
            throw new TikaUnavailableException("Tika returned error status: " + e.getStatusCode(), e);
        }
    }
}
