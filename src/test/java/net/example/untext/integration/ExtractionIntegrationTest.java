package net.example.untext.integration;

import net.example.untext.dto.ExtractionResponse;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

@Disabled
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class ExtractionIntegrationTest {

    static final String TIKA_IMAGE = "apache/tika:3.2.3.0";

    @Container
    static GenericContainer<?> tika = new GenericContainer<>(DockerImageName.parse(TIKA_IMAGE))
            .withExposedPorts(9998)
            .waitingFor(Wait.forHttp("/").forStatusCode(200))
            .withStartupTimeout(Duration.ofMinutes(3));

    @Autowired
    private TestRestTemplate restTemplate;

    @DynamicPropertySource
    static void tikaProperties(DynamicPropertyRegistry registry) {
        registry.add("extractor.tika.base-url",
                () -> "http://" + tika.getHost() + ":" + tika.getMappedPort(9998));
    }

    @Test
    void extract_plainTextFile_returnsExtractedText() {
        String content = "Hello from sample text file. This is a test document.";
        byte[] bytes = content.getBytes(StandardCharsets.UTF_8);

        ResponseEntity<ExtractionResponse> response = postFile(bytes, "sample.txt", "text/plain");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().charCount()).isGreaterThan(0);
        assertThat(response.getBody().text()).contains("Hello from sample text file");
        assertThat(response.getBody().filename()).isEqualTo("sample.txt");
    }

    @Test
    void extract_htmlContent_returnsPlainText() {
        String html = "<html><body><h1>Hello</h1><p>World from HTML</p></body></html>";
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);

        ResponseEntity<ExtractionResponse> response = postFile(bytes, "page.html", "text/html");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().text()).contains("Hello");
        assertThat(response.getBody().charCount()).isGreaterThan(0);
    }

    @Test
    void extract_emptyFile_returns400() {
        ResponseEntity<String> response = postFileRaw(new byte[0], "empty.txt", "text/plain");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    private ResponseEntity<ExtractionResponse> postFile(byte[] content, String filename, String mediaType) {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", namedResource(content, filename, mediaType));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        return restTemplate.exchange(
                "/api/v1/extract",
                HttpMethod.POST,
                new HttpEntity<>(body, headers),
                ExtractionResponse.class);
    }

    private ResponseEntity<String> postFileRaw(byte[] content, String filename, String mediaType) {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", namedResource(content, filename, mediaType));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        return restTemplate.exchange(
                "/api/v1/extract",
                HttpMethod.POST,
                new HttpEntity<>(body, headers),
                String.class);
    }

    private HttpEntity<ByteArrayResource> namedResource(byte[] content, String filename, String mediaType) {
        ByteArrayResource resource = new ByteArrayResource(content) {
            @Override
            public String getFilename() {
                return filename;
            }
        };
        HttpHeaders partHeaders = new HttpHeaders();
        partHeaders.setContentType(MediaType.parseMediaType(mediaType));
        return new HttpEntity<>(resource, partHeaders);
    }
}
