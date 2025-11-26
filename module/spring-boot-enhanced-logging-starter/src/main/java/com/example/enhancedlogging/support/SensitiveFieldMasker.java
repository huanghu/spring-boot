package com.example.enhancedlogging.support;

/**
 * Sensitive Field Masker Interface
 * Defines the contract for masking sensitive information in logs.
 *
 * @author Example
 */
public interface SensitiveFieldMasker {

    /**
     * Masks sensitive information in the given log message.
     *
     * @param message the original log message
     * @return the masked log message
     */
    String mask(String message);

    /**
     * Masks sensitive information in the given log message with the specified field patterns.
     *
     * @param message the original log message
     * @param fieldPatterns a map of field names to their masking patterns
     * @return the masked log message
     */
    String mask(String message, java.util.Map<String, String> fieldPatterns);
}
