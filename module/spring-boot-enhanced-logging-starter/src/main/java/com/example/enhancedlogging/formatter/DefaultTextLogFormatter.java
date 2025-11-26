package com.example.enhancedlogging.formatter;

import org.slf4j.event.Level;
import org.slf4j.helpers.MessageFormatter;
import org.springframework.util.StringUtils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;

/**
 * Default Text Log Formatter
 * Provides text format implementation for log messages.
 *
 * @author Example
 */
public class DefaultTextLogFormatter implements LogFormatter {

    private static final String DEFAULT_PATTERN = "%d{yyyy-MM-dd HH:mm:ss.SSS} %-5level %logger{36} - %msg%n";
    private static final String DATE_PATTERN = "yyyy-MM-dd HH:mm:ss.SSS";
    private static final SimpleDateFormat DATE_FORMATTER = new SimpleDateFormat(DATE_PATTERN);

    static {
        DATE_FORMATTER.setTimeZone(TimeZone.getDefault());
    }

    private final String pattern;

    /**
     * Default constructor with default pattern.
     */
    public DefaultTextLogFormatter() {
        this.pattern = DEFAULT_PATTERN;
    }

    /**
     * Constructor with custom pattern.
     *
     * @param pattern the log pattern
     */
    public DefaultTextLogFormatter(String pattern) {
        this.pattern = StringUtils.hasText(pattern) ? pattern : DEFAULT_PATTERN;
    }

    @Override
    public String format(Level level, String message, Throwable throwable) {
        return format(level, message, throwable, Map.of());
    }

    @Override
    public String format(Level level, String message, Throwable throwable, Map<String, String> mdcContext) {
        String formattedMessage = pattern;

        // Replace date pattern
        String timestamp = DATE_FORMATTER.format(new Date());
        formattedMessage = formattedMessage.replace("%d{" + DATE_PATTERN + "}", timestamp);

        // Replace level
        formattedMessage = formattedMessage.replace("%-5level", String.format("%-5s", level.name()));

        // Replace logger name (simplified for this example)
        formattedMessage = formattedMessage.replace("%logger{36}", "logger-name");

        // Replace message
        formattedMessage = formattedMessage.replace("%msg", message);

        // Replace MDC fields
        for (Map.Entry<String, String> entry : mdcContext.entrySet()) {
            formattedMessage = formattedMessage.replace("%X{" + entry.getKey() + "}", entry.getValue());
        }

        // Add throwable stack trace if present
        if (throwable != null) {
            formattedMessage += System.lineSeparator() + getStackTrace(throwable);
        }

        return formattedMessage;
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
