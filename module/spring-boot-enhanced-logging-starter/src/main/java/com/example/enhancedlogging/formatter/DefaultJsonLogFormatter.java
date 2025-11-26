package com.example.enhancedlogging.formatter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.event.Level;
import org.springframework.util.StringUtils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;

/**
 * Default JSON Log Formatter
 * Provides JSON format implementation for log messages.
 *
 * @author Example
 */
public class DefaultJsonLogFormatter implements LogFormatter {

    private static final String DATE_PATTERN = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX";
    private static final SimpleDateFormat DATE_FORMATTER = new SimpleDateFormat(DATE_PATTERN);

    static {
        DATE_FORMATTER.setTimeZone(TimeZone.getDefault());
    }

    private final ObjectMapper objectMapper;

    /**
     * Default constructor with default ObjectMapper.
     */
    public DefaultJsonLogFormatter() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.findAndRegisterModules();
    }

    /**
     * Constructor with custom ObjectMapper.
     *
     * @param objectMapper the custom ObjectMapper
     */
    public DefaultJsonLogFormatter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.objectMapper.findAndRegisterModules();
    }

    @Override
    public String format(Level level, String message, Throwable throwable) {
        return format(level, message, throwable, Map.of());
    }

    @Override
    public String format(Level level, String message, Throwable throwable, Map<String, String> mdcContext) {
        Map<String, Object> logMap = new HashMap<>();

        // Add timestamp
        logMap.put("timestamp", DATE_FORMATTER.format(new Date()));

        // Add level
        logMap.put("level", level.name());

        // Add logger name (simplified for this example)
        logMap.put("logger", "logger-name");

        // Add message
        logMap.put("message", message);

        // Add MDC context
        if (!mdcContext.isEmpty()) {
            logMap.put("mdc", mdcContext);
        }

        // Add throwable info if present
        if (throwable != null) {
            Map<String, Object> throwableMap = new HashMap<>();
            throwableMap.put("className", throwable.getClass().getName());
            throwableMap.put("message", throwable.getMessage());
            throwableMap.put("stackTrace", getStackTrace(throwable));
            logMap.put("throwable", throwableMap);
        }

        try {
            return objectMapper.writeValueAsString(logMap);
        } catch (JsonProcessingException e) {
            // Fallback to text format if JSON serialization fails
            return new DefaultTextLogFormatter().format(level, message, throwable, mdcContext);
        }
    }

    /**
     * Converts a throwable to its stack trace string.
     *
     * @param throwable the throwable
     * @return the stack trace string
     */
    private String getStackTrace(Throwable throwable) {
        StringBuilder sb = new StringBuilder();
        for (StackTraceElement element : throwable.getStackTrace()) {
            sb.append(element.toString()).append(System.lineSeparator());
        }
        return sb.toString();
    }
}
