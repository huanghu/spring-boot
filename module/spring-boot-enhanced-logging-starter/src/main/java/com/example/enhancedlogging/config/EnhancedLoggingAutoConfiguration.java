package com.example.enhancedlogging.config;

import com.example.enhancedlogging.EnhancedLogger;
import com.example.enhancedlogging.formatter.LogFormatter;
import com.example.enhancedlogging.formatter.DefaultJsonLogFormatter;
import com.example.enhancedlogging.formatter.DefaultTextLogFormatter;
import com.example.enhancedlogging.masker.SensitiveFieldMasker;
import com.example.enhancedlogging.masker.DefaultSensitiveFieldMasker;
import com.example.enhancedlogging.mdc.MdcInjector;
import com.example.enhancedlogging.limiter.LoggingRateLimiter;
import com.example.enhancedlogging.output.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * 增强日志自动配置类
 * Spring Boot自动配置的核心类
 * 
 * @author Spring Boot Enhanced Logging Team
 * @version 1.0.0
 */
@Configuration
@EnableConfigurationProperties(EnhancedLoggingProperties.class)
@ConditionalOnProperty(prefix = "enhanced.logging", name = "enabled", havingValue = "true", matchIfMissing = true)
public class EnhancedLoggingAutoConfiguration {
    
    private static final Logger logger = LoggerFactory.getLogger(EnhancedLoggingAutoConfiguration.class);
    
    private final EnhancedLoggingProperties properties;
    
    public EnhancedLoggingAutoConfiguration(EnhancedLoggingProperties properties) {
        this.properties = properties;
        logger.info("EnhancedLoggingAutoConfiguration initialized with properties: {}", properties);
    }
    
    /**
     * 配置MDC注入器
     * 
     * @return MDC注入器
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "enhanced.logging.mdc", name = "enabled", havingValue = "true", matchIfMissing = true)
    public MdcInjector mdcInjector() {
        logger.debug("Creating MdcInjector bean");
        return new MdcInjector(
            properties.getMdc().isAutoInjectRequestId(),
            properties.getMdc().isAutoInjectTraceId(),
            properties.getMdc().getCustomFields()
        );
    }
    
    /**
     * 配置日志限流器
     * 
     * @return 日志限流器
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "enhanced.logging.rate-limit", name = "enabled", havingValue = "true", matchIfMissing = true)
    public LoggingRateLimiter loggingRateLimiter() {
        logger.debug("Creating LoggingRateLimiter bean");
        return new LoggingRateLimiter(
            properties.getRateLimit().isEnabled(),
            properties.getRateLimit().getMaxQps(),
            properties.getRateLimit().getSamplingRate(),
            properties.getRateLimit().isResetOnNewSecond()
        );
    }
    
    /**
     * 配置敏感字段脱敏器
     * 
     * @return 脱敏器
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "enhanced.logging.masking", name = "enabled", havingValue = "true", matchIfMissing = true)
    public SensitiveFieldMasker sensitiveFieldMasker() {
        logger.debug("Creating SensitiveFieldMasker bean");
        return new DefaultSensitiveFieldMasker(properties.getMasking().getFields());
    }
    
    /**
     * 配置控制台日志写入器
     * 
     * @return 控制台日志写入器
     */
    @Bean
    @ConditionalOnMissingBean(name = "consoleLogWriter")
    @ConditionalOnProperty(prefix = "enhanced.logging.console", name = "enabled", havingValue = "true", matchIfMissing = true)
    public ConsoleLogWriter consoleLogWriter() {
        logger.debug("Creating ConsoleLogWriter bean");
        LogFormatter formatter = createFormatter(properties.getConsole().getFormat());
        return new ConsoleLogWriter(
            formatter,
            properties.getConsole().isUseColor(),
            properties.getConsole().isUseErrorStreamForErrors()
        );
    }
    
    /**
     * 配置文件日志写入器
     * 
     * @return 文件日志写入器
     */
    @Bean
    @ConditionalOnMissingBean(name = "fileLogWriter")
    @ConditionalOnProperty(prefix = "enhanced.logging.file", name = "enabled", havingValue = "true", matchIfMissing = false)
    public FileLogWriter fileLogWriter() {
        logger.debug("Creating FileLogWriter bean");
        LogFormatter formatter = createFormatter(properties.getFile().getFormat());
        return new FileLogWriter(
            properties.getFile().getPath(),
            properties.getFile().getPrefix(),
            properties.getFile().isDailyRolling(),
            formatter
        );
    }
    
    /**
     * 配置HTTP日志发送器
     * 
     * @return HTTP日志发送器
     */
    @Bean
    @ConditionalOnMissingBean(name = "httpLogSender")
    @ConditionalOnProperty(prefix = "enhanced.logging.http", name = "enabled", havingValue = "true", matchIfMissing = false)
    public HttpLogSender httpLogSender() {
        logger.debug("Creating HttpLogSender bean");
        LogFormatter formatter = createFormatter(properties.getHttp().getFormat());
        return new HttpLogSender(
            properties.getHttp().getEndpoint(),
            properties.getHttp().getApiKey(),
            properties.getHttp().getTimeout(),
            properties.getHttp().getRetryCount(),
            properties.getHttp().isAsync(),
            formatter
        );
    }
    
    /**
     * 配置主增强日志器
     * 
     * @return 增强日志器
     */
    @Bean
    @Primary
    @ConditionalOnMissingBean
    public EnhancedLogger enhancedLogger() {
        logger.debug("Creating primary EnhancedLogger bean");
        return EnhancedLogger.getLogger("EnhancedLogger", properties);
    }
    
    /**
     * 创建格式化器
     * 
     * @param format 格式类型
     * @return 格式化器
     */
    private LogFormatter createFormatter(String format) {
        if ("json".equalsIgnoreCase(format)) {
            return new DefaultJsonLogFormatter();
        } else {
            return new DefaultTextLogFormatter();
        }
    }
    
    /**
     * 配置增强日志器工厂
     * 
     * @return 增强日志器工厂
     */
    @Bean
    @ConditionalOnMissingBean
    public EnhancedLoggerFactory enhancedLoggerFactory() {
        logger.debug("Creating EnhancedLoggerFactory bean");
        return new EnhancedLoggerFactory(properties);
    }
    
    /**
     * 增强日志器工厂类
     */
    public static class EnhancedLoggerFactory {
        
        private final EnhancedLoggingProperties properties;
        
        public EnhancedLoggerFactory(EnhancedLoggingProperties properties) {
            this.properties = properties;
        }
        
        /**
         * 获取增强日志器
         * 
         * @param clazz 类
         * @return 增强日志器
         */
        public EnhancedLogger getLogger(Class<?> clazz) {
            return EnhancedLogger.getLogger(clazz.getName(), properties);
        }
        
        /**
         * 获取增强日志器
         * 
         * @param name Logger名称
         * @return 增强日志器
         */
        public EnhancedLogger getLogger(String name) {
            return EnhancedLogger.getLogger(name, properties);
        }
    }
}