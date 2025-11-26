package com.example.enhancedlogging.core;

import com.example.enhancedlogging.config.EnhancedLoggingProperties;
import com.example.enhancedlogging.output.LogWriter;
import com.example.enhancedlogging.support.LoggingRateLimiter;
import com.example.enhancedlogging.support.MdcInjector;
import com.example.enhancedlogging.support.SensitiveFieldMasker;
import org.slf4j.MDC;
import org.slf4j.event.Level;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;

/**
 * Enhanced Logger
 * Core entry point for enhanced logging functionality.
 *
 * @author Example
 */
@Component
public class EnhancedLogger {

    private final EnhancedLoggingProperties properties;
    private final Collection<LogWriter> logWriters;
    private final SensitiveFieldMasker sensitiveFieldMasker;
    private final LoggingRateLimiter loggingRateLimiter;
    private final MdcInjector mdcInjector;

    /**
     * Constructor with all required dependencies.
     *
     * @param properties the enhanced logging properties
     * @param logWriters the log writers
     * @param sensitiveFieldMasker the sensitive field masker
     * @param loggingRateLimiter the logging rate limiter
     * @param mdcInjector the MDC injector
     */
    public EnhancedLogger(
            EnhancedLoggingProperties properties,
            Collection<LogWriter> logWriters,
            SensitiveFieldMasker sensitiveFieldMasker,
            LoggingRateLimiter loggingRateLimiter,
            MdcInjector mdcInjector) {
        this.properties = properties;
        this.logWriters = logWriters;
        this.sensitiveFieldMasker = sensitiveFieldMasker;
        this.loggingRateLimiter = loggingRateLimiter;
        this.mdcInjector = mdcInjector;
    }

    /**
     * Logs a message at the specified level.
     *
     * @param level the log level
     * @param message the log message
     */
    public void log(Level level, String message) {
        log(level, message, null);
    }

    /**
     * Logs a message with throwable at the specified level.
     *
     * @param level the log level
     * @param message the log message
     * @param throwable the throwable
     */
    public void log(Level level, String message, Throwable throwable) {
        if (!properties.isEnabled()) {
            return;
        }

        // Check if log should be allowed based on rate limiting and sampling
        if (!loggingRateLimiter.allowLog()) {
            return;
        }

        // Inject MDC fields
        mdcInjector.inject();

        try {
            // Mask sensitive information
            String maskedMessage = sensitiveFieldMasker.mask(message, properties.getSensitive().getFields());

            // Get MDC context
            Map<String, String> mdcContext = MDC.getCopyOfContextMap();

            // Write to all enabled log writers
            for (LogWriter logWriter : logWriters) {
                logWriter.write(level, maskedMessage, throwable, mdcContext);
            }
        } finally {
            // Clear MDC fields
            mdcInjector.clear();
        }
    }

    // Convenience methods for different log levels

    /**
     * Logs a trace message.
     *
     * @param message the log message
     */
    public void trace(String message) {
        log(Level.TRACE, message);
    }

    /**
     * Logs a trace message with throwable.
     *
     * @param message the log message
     * @param throwable the throwable
     */
    public void trace(String message, Throwable throwable) {
        log(Level.TRACE, message, throwable);
    }

    /**
     * Logs a debug message.
     *
     * @param message the log message
     */
    public void debug(String message) {
        log(Level.DEBUG, message);
    }

    /**
     * Logs a debug message with throwable.
     *
     * @param message the log message
     * @param throwable the throwable
     */
    public void debug(String message, Throwable throwable) {
        log(Level.DEBUG, message, throwable);
    }

    /**
     * Logs an info message.
     *
     * @param message the log message
     */
    public void info(String message) {
        log(Level.INFO, message);
    }

    /**
     * Logs an info message with throwable.
     *
     * @param message the log message
     * @param throwable the throwable
     */
    public void info(String message, Throwable throwable) {
        log(Level.INFO, message, throwable);
    }

    /**
     * Logs a warn message.
     *
     * @param message the log message
     */
    public void warn(String message) {
        log(Level.WARN, message);
    }

    /**
     * Logs a warn message with throwable.
     *
     * @param message the log message
     * @param throwable the throwable
     */
    public void warn(String message, Throwable throwable) {
        log(Level.WARN, message, throwable);
    }

    /**
     * Logs an error message.
     *
     * @param message the log message
     */
    public void error(String message) {
        log(Level.ERROR, message);
    }

    /**
     * Logs an error message with throwable.
     *
     * @param message the log message
     * @param throwable the throwable
     */
    public void error(String message, Throwable throwable) {
        log(Level.ERROR, message, throwable);
    }
}
