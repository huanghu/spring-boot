package com.example.enhancedlogging.core;

import lombok.Getter;

/**
 * Logging Output Target Enum
 * Defines the possible targets where logs can be sent.
 *
 * @author Example
 */
@Getter
public enum LoggingOutputTarget {
    /**
     * Console output target (standard output/error).
     */
    CONSOLE("Console output"),
    /**
     * File output target (log files).
     */
    FILE("File output"),
    /**
     * HTTP output target (send logs to a remote HTTP endpoint).
     */
    HTTP("HTTP output");

    /**
     * Description of the output target.
     */
    private final String description;

    /**
     * Constructor with description.
     *
     * @param description the description of the output target
     */
    LoggingOutputTarget(String description) {
        this.description = description;
    }
}
