package com.example.enhancedlogging.formatter;

import org.slf4j.event.Level;

/**
 * Log Formatter Interface
 * Defines the contract for formatting log messages.
 *
 * @author Example
 */
public interface LogFormatter {

    /**
     * Formats a log message with the given parameters.
     *
     * @param level the log level
     * @param message the log message
     * @param throwable the throwable (optional)
     * @return the formatted log message
     */
    String format(Level level, String message, Throwable throwable);

    /**
     * Formats a log message with the given parameters and MDC context.
     *
     * @param level the log level
     * @param message the log message
     * @param throwable the throwable (optional)
     * @param mdcContext the MDC context map
     * @return the formatted log message
     */
    String format(Level level, String message, Throwable throwable, java.util.Map<String, String> mdcContext);
}
