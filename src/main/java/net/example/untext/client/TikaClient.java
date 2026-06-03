package net.example.untext.client;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PutExchange;

@HttpExchange(url = "/tika", accept = "text/plain")
public interface TikaClient {

    @PutExchange
    String extractText(@RequestBody byte[] content,
                       @RequestHeader("Content-Type") String contentType);

    @GetExchange(url = "/")
    String ping();
}
