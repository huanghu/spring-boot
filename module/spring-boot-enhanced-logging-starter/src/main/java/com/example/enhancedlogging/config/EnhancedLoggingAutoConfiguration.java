package com.example.enhancedlogging.config;

import com.example.enhancedlogging.core.EnhancedLogger;
import com.example.enhancedlogging.core.LoggingOutputTarget;
import com.example.enhancedlogging.formatter.DefaultJsonLogFormatter;
import com.example.enhancedlogging.formatter.DefaultTextLogFormatter;
import com.example.enhancedlogging.formatter.LogFormatter;
import com.example.enhancedlogging.output.ConsoleLogWriter;
import com.example.enhancedlogging.output.FileLogWriter;
import com.example.enhancedlogging.output.HttpLogSender;
import com.example.enhancedlogging.output.LogWriter;
import com.example.enhancedlogging.support.DefaultSensitiveFieldMasker;
import com.example.enhancedlogging.support.LoggingRateLimiter;
import com.example.enhancedlogging.support.MdcInjector;
import com.example.enhancedlogging.support.SensitiveFieldMasker;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Set;

/**
 * Enhanced Logging Auto Configuration
 * Automatically configures all enhanced logging components.
 *
 * @author Example
 */
@Configuration
@EnableConfigurationProperties(EnhancedLoggingProperties.class)
@ConditionalOnProperty(prefix = "enhanced.logging", name = "enabled", havingValue = "true", matchIfMissing = true)
public class EnhancedLoggingAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public LogFormatter logFormatter(EnhancedLoggingProperties properties) {
        String format = properties.getOutput().getFormat().toUpperCase();

        switch (format) {
            case "JSON":
                return new DefaultJsonLogFormatter(new ObjectMapper());
            case "TEXT":
            case "COMPACT":
            default:
                return new DefaultTextLogFormatter(properties.getOutput().getConsole().getPattern());
        }
    }

    @Bean
    @ConditionalOnMissingBean
    public SensitiveFieldMasker sensitiveFieldMasker(EnhancedLoggingProperties properties) {
        try {
            return properties.getSensitive().getMaskerClass().newInstance();
        } catch (InstantiationException | IllegalAccessException e) {
            // Fallback to default masker if custom one can't be instantiated
            return new DefaultSensitiveFieldMasker();
        }
    }

    @Bean
    @ConditionalOnMissingBean
    public MdcInjector mdcInjector(EnhancedLoggingProperties properties) {
        return new MdcInjector(properties.getMdc());
    }

    @Bean
    @ConditionalOnMissingBean
    public LoggingRateLimiter loggingRateLimiter(EnhancedLoggingProperties properties) {
        return new LoggingRateLimiter(properties.getSampling());
    }

    @Bean
    @ConditionalOnMissingBean
    public ConsoleLogWriter consoleLogWriter(EnhancedLoggingProperties properties, LogFormatter logFormatter) {
        return new ConsoleLogWriter(properties.getOutput().getConsole(), logFormatter);
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "enhanced.logging.output.file", name = "enabled", havingValue = "true")
    public FileLogWriter fileLogWriter(EnhancedLoggingProperties properties, LogFormatter logFormatter) {
        return new FileLogWriter(properties.getOutput().getFile(), logFormatter);
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "enhanced.logging.output.http", name = "enabled", havingValue = "true")
    public HttpLogSender httpLogSender(EnhancedLoggingProperties properties, LogFormatter logFormatter) {
        return new HttpLogSender(properties.getOutput().getHttp(), logFormatter);
    }

    @Bean
    @ConditionalOnMissingBean
    public EnhancedLogger enhancedLogger(
            EnhancedLoggingProperties properties,
            Collection<LogWriter> logWriters,
            SensitiveFieldMasker sensitiveFieldMasker,
            LoggingRateLimiter loggingRateLimiter,
            MdcInjector mdcInjector) {
        return new EnhancedLogger(properties, logWriters, sensitiveFieldMasker, loggingRateLimiter, mdcInjector);
    }
}
