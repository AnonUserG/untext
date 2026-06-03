package net.example.untext.service;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import net.example.untext.client.TikaClient;
import net.example.untext.dto.ExtractionResponse;
import net.example.untext.exception.TikaTimeoutException;
import net.example.untext.exception.TikaUnavailableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.ResourceAccessException;

import java.net.SocketTimeoutException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TikaExtractionServiceTest {

    @Mock
    private TikaClient tikaClient;

    private TikaExtractionService service;

    @BeforeEach
    void setUp() {
        service = new TikaExtractionService(tikaClient, new SimpleMeterRegistry());
    }

    @Test
    void extract_returnsCorrectResponse() {
        byte[] content = "Hello World".getBytes();
        when(tikaClient.extractText(eq(content), eq("text/plain"))).thenReturn("Hello World");

        ExtractionResponse response = service.extract("test.txt", "text/plain", content);

        assertThat(response.filename()).isEqualTo("test.txt");
        assertThat(response.contentType()).isEqualTo("text/plain");
        assertThat(response.text()).isEqualTo("Hello World");
        assertThat(response.charCount()).isEqualTo(11);
    }

    @Test
    void extract_stripsWhitespaceFromText() {
        byte[] content = "data".getBytes();
        when(tikaClient.extractText(any(), any())).thenReturn("  trimmed text  \n");

        ExtractionResponse response = service.extract("file.txt", "text/plain", content);

        assertThat(response.text()).isEqualTo("trimmed text");
        assertThat(response.charCount()).isEqualTo(12);
    }

    @Test
    void extract_nullTikaResponse_returnsEmptyText() {
        byte[] content = "data".getBytes();
        when(tikaClient.extractText(any(), any())).thenReturn(null);

        ExtractionResponse response = service.extract("empty.bin", "application/octet-stream", content);

        assertThat(response.text()).isEmpty();
        assertThat(response.charCount()).isZero();
    }

    @Test
    void extract_connectionError_throwsTikaUnavailableException() {
        when(tikaClient.extractText(any(), any()))
                .thenThrow(new ResourceAccessException("Connection refused"));

        assertThatThrownBy(() -> service.extract("file.txt", "text/plain", "data".getBytes()))
                .isInstanceOf(TikaUnavailableException.class)
                .hasMessageContaining("unavailable");
    }

    @Test
    void extract_socketTimeout_throwsTikaTimeoutException() {
        when(tikaClient.extractText(any(), any()))
                .thenThrow(new ResourceAccessException("Read timed out",
                        new SocketTimeoutException("Read timed out")));

        assertThatThrownBy(() -> service.extract("file.txt", "text/plain", "data".getBytes()))
                .isInstanceOf(TikaTimeoutException.class)
                .hasMessageContaining("timed out");
    }
}
