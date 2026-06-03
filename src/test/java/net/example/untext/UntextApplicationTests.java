package net.example.untext;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
        "extractor.tika.base-url=http://localhost:9998",
        "extractor.tika.connect-timeout=1s",
        "extractor.tika.read-timeout=5s"
})
class UntextApplicationTests {

    @Test
    void contextLoads() {
    }

}
