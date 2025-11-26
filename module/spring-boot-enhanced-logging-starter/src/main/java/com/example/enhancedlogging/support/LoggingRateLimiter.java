package com.example.enhancedlogging.support;

import com.example.enhancedlogging.config.EnhancedLoggingProperties;
import com.google.common.util.concurrent.RateLimiter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Random;

/**
 * Logging Rate Limiter
 * Handles log sampling and rate limiting to control the volume of logs generated.
 *
 * @author Example
 */
public class LoggingRateLimiter {

    private static final Logger logger = LoggerFactory.getLogger(LoggingRateLimiter.class);

    private final EnhancedLoggingProperties.Sampling samplingConfig;
    private final RateLimiter rateLimiter;
    private final Random random;

    /**
     * Constructor with sampling configuration.
     *
     * @param samplingConfig the sampling configuration
     */
    public LoggingRateLimiter(EnhancedLoggingProperties.Sampling samplingConfig) {
        this.samplingConfig = samplingConfig;
        this.rateLimiter = RateLimiter.create(samplingConfig.getMaxQps());
        this.random = new Random();
    }

    /**
     * Determines whether a log message should be allowed based on sampling rate and QPS limit.
     *
     * @return true if the log should be allowed, false otherwise
     */
    public boolean allowLog() {
        if (!samplingConfig.isEnabled()) {
            return true;
        }

        // Check QPS limit first
        if (!rateLimiter.tryAcquire()) {
            return false;
        }

        // Check sampling rate
        double rate = samplingConfig.getRate();
        if (rate >= 1.0) {
            return true;
        }

        if (rate <= 0.0) {
            return false;
        }

        return random.nextDouble() <= rate;
    }
}
