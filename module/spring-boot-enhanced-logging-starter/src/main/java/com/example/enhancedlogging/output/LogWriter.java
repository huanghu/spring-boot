package com.example.enhancedlogging.output;

import org.slf4j.event.Level;

/**
 * Log Writer Interface
 * Defines the contract for writing logs to different targets.
 *
 * @author Example
 */
public interface LogWriter {

    /**
     * Writes a log message to the target.
     *
     * @param level the log level
     * @param message the log message
     * @param throwable the throwable (optional)
     * @param mdcContext the MDC context map
     */
    void write(Level level, String message, Throwable throwable, java.util.Map<String, String> mdcContext);
}
