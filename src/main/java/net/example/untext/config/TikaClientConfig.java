package net.example.untext.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.example.untext.client.TikaClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

import java.nio.charset.StandardCharsets;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class TikaClientConfig {

    private final TikaProperties tikaProperties;

    @Bean
    public TikaClient tikaClient() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(tikaProperties.connectTimeout());
        factory.setReadTimeout(tikaProperties.readTimeout());

        // Tika возвращает text/plain без явного charset — форсируем UTF-8 при декодировании
        RestClient restClient = RestClient.builder()
                .baseUrl(tikaProperties.baseUrl())
                .requestFactory(factory)
                .messageConverters(converters -> {
                    converters.removeIf(c -> c instanceof StringHttpMessageConverter);
                    converters.add(0, new StringHttpMessageConverter(StandardCharsets.UTF_8));
                })
                .build();

        log.info("Tika client configured: baseUrl={}, connectTimeout={}, readTimeout={}",
                tikaProperties.baseUrl(), tikaProperties.connectTimeout(), tikaProperties.readTimeout());

        return HttpServiceProxyFactory
                .builderFor(RestClientAdapter.create(restClient))
                .build()
                .createClient(TikaClient.class);
    }
}
