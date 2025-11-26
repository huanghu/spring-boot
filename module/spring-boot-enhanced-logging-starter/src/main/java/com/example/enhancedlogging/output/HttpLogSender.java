package com.example.enhancedlogging.output;

import com.example.enhancedlogging.config.EnhancedLoggingProperties;
import com.example.enhancedlogging.formatter.LogFormatter;
import org.slf4j.event.Level;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * HTTP Log Sender
 * Sends logs to a remote HTTP endpoint.
 *
 * @author Example
 */
@Component
public class HttpLogSender implements LogWriter {

    private final EnhancedLoggingProperties.Output.Http httpConfig;
    private final LogFormatter logFormatter;
    private final RestTemplate restTemplate;

    /**
     * Constructor with HTTP configuration and log formatter.
     *
     * @param httpConfig the HTTP configuration
     * @param logFormatter the log formatter
     */
    public HttpLogSender(EnhancedLoggingProperties.Output.Http httpConfig, LogFormatter logFormatter) {
        this.httpConfig = httpConfig;
        this.logFormatter = logFormatter;
        this.restTemplate = createRestTemplate();
    }

    @Override
    public void write(Level level, String message, Throwable throwable, Map<String, String> mdcContext) {
        if (!httpConfig.isEnabled()) {
            return;
        }

        try {
            String formattedMessage = logFormatter.format(level, message, throwable, mdcContext);

            // Create HTTP headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setAcceptCharset(java.nio.charset.Charset.forName(StandardCharsets.UTF_8.name()));

            // Add custom headers
            headers.putAll(httpConfig.getHeaders());

            // Create HTTP entity
            HttpEntity<String> entity = new HttpEntity<>(formattedMessage, headers);

            // Send HTTP request
            restTemplate.exchange(
                    httpConfig.getUrl(),
                    HttpMethod.valueOf(httpConfig.getMethod()),
                    entity,
                    String.class
            );
        } catch (Exception e) {
            // Handle HTTP send error
            System.err.println("Failed to send log to HTTP endpoint: " + e.getMessage());
        }
    }

    /**
     * Creates a RestTemplate with configured timeouts.
     *
     * @return the configured RestTemplate
     */
    private RestTemplate createRestTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(httpConfig.getConnectTimeout());
        factory.setReadTimeout(httpConfig.getReadTimeout());

        return new RestTemplate(factory);
    }
}
