package com.example.enhancedlogging.support;

import com.example.enhancedlogging.config.EnhancedLoggingProperties;
import org.slf4j.MDC;
import org.springframework.util.StringUtils;

import java.util.Map;
import java.util.UUID;

/**
 * MDC (Mapped Diagnostic Context) Injector
 * Automatically injects common diagnostic fields into MDC.
 *
 * @author Example
 */
public class MdcInjector {

    private final EnhancedLoggingProperties.Mdc mdcConfig;

    /**
     * Constructor with MDC configuration.
     *
     * @param mdcConfig the MDC configuration
     */
    public MdcInjector(EnhancedLoggingProperties.Mdc mdcConfig) {
        this.mdcConfig = mdcConfig;
    }

    /**
     * Injects configured MDC fields into the current thread's MDC context.
     */
    public void inject() {
        if (!mdcConfig.isEnabled()) {
            return;
        }

        // Inject request ID
        if (mdcConfig.isInjectRequestId() && !MDC.containsKey("requestId")) {
            MDC.put("requestId", generateRequestId());
        }

        // Inject timestamp
        if (mdcConfig.isInjectTimestamp() && !MDC.containsKey("timestamp")) {
            MDC.put("timestamp", String.valueOf(System.currentTimeMillis()));
        }

        // Inject thread name
        if (mdcConfig.isInjectThread() && !MDC.containsKey("thread")) {
            MDC.put("thread", Thread.currentThread().getName());
        }

        // Inject trace ID (if available from context)
        if (mdcConfig.isInjectTraceId() && !MDC.containsKey("traceId")) {
            String traceId = getTraceIdFromContext();
            if (StringUtils.hasText(traceId)) {
                MDC.put("traceId", traceId);
            }
        }

        // Inject span ID (if available from context)
        if (mdcConfig.isInjectSpanId() && !MDC.containsKey("spanId")) {
            String spanId = getSpanIdFromContext();
            if (StringUtils.hasText(spanId)) {
                MDC.put("spanId", spanId);
            }
        }

        // Inject custom fields
        for (Map.Entry<String, String> entry : mdcConfig.getCustomFields().entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            if (!MDC.containsKey(key)) {
                MDC.put(key, value);
            }
        }
    }

    /**
     * Clears all injected MDC fields.
     */
    public void clear() {
        if (!mdcConfig.isEnabled()) {
            return;
        }

        MDC.clear();
    }

    /**
     * Generates a new request ID.
     *
     * @return a unique request ID
     */
    private String generateRequestId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }

    /**
     * Retrieves trace ID from the current context (e.g., Spring Cloud Sleuth).
     *
     * @return the trace ID or null if not available
     */
    private String getTraceIdFromContext() {
        // In a real implementation, this would retrieve from Spring Cloud Sleuth or similar
        return null;
    }

    /**
     * Retrieves span ID from the current context (e.g., Spring Cloud Sleuth).
     *
     * @return the span ID or null if not available
     */
    private String getSpanIdFromContext() {
        // In a real implementation, this would retrieve from Spring Cloud Sleuth or similar
        return null;
    }
}
