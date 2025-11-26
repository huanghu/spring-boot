package com.example.enhancedlogging.support;

import org.springframework.util.StringUtils;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Default Sensitive Field Masker
 * Provides default implementation for masking sensitive information in logs.
 * Uses regular expressions to match and mask sensitive fields.
 *
 * @author Example
 */
public class DefaultSensitiveFieldMasker implements SensitiveFieldMasker {

    private static final String DEFAULT_MASK = "***";
    private static final String DEFAULT_PATTERN = "%s=([^&]+)";

    @Override
    public String mask(String message) {
        // Default implementation with common sensitive fields
        Map<String, String> defaultFields = Map.of(
                "password", DEFAULT_PATTERN,
                "secret", DEFAULT_PATTERN,
                "key", DEFAULT_PATTERN,
                "token", DEFAULT_PATTERN,
                "idCard", "idCard=(\\d{6})\\d{8}(\\d{4})",
                "phone", "phone=(\\d{3})\\d{4}(\\d{4})"
        );
        return mask(message, defaultFields);
    }

    @Override
    public String mask(String message, Map<String, String> fieldPatterns) {
        if (!StringUtils.hasText(message) || fieldPatterns.isEmpty()) {
            return message;
        }

        StringBuilder maskedMessage = new StringBuilder(message);

        for (Map.Entry<String, String> entry : fieldPatterns.entrySet()) {
            String fieldName = entry.getKey();
            String pattern = entry.getValue();
            String regex;

            // Use custom pattern if provided, otherwise default to key=value pattern
            if (pattern.contains("%s")) {
                regex = String.format(pattern, fieldName);
            } else {
                regex = pattern;
            }

            Pattern compiledPattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
            Matcher matcher = compiledPattern.matcher(maskedMessage);

            // Replace matches with masked version
            StringBuffer sb = new StringBuffer();
            while (matcher.find()) {
                String replacement = matcher.group(0);
                if (matcher.groupCount() > 0) {
                    // If there are groups, preserve prefix and suffix
                    StringBuilder replacementBuilder = new StringBuilder();
                    for (int i = 1; i <= matcher.groupCount(); i++) {
                        replacementBuilder.append(matcher.group(i));
                        if (i < matcher.groupCount()) {
                            replacementBuilder.append(DEFAULT_MASK);
                        }
                    }
                    replacement = String.format(pattern, replacementBuilder);
                } else {
                    // If no groups, replace entire match with mask
                    replacement = fieldName + "=" + DEFAULT_MASK;
                }
                matcher.appendReplacement(sb, replacement);
            }
            matcher.appendTail(sb);
            maskedMessage = sb;
        }

        return maskedMessage.toString();
    }
}
