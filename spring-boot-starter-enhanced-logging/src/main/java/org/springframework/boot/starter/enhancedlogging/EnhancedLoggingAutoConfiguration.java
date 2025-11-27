package org.springframework.boot.starter.enhancedlogging;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 增强型日志自动配置类
 * <p>
 * 实现 Spring Boot 的自动装配机制，根据配置自动创建和配置所有日志组件
 * </p>
 *
 * @author Spring Boot Starter Developer
 * @since 1.0.0
 */
@Configuration
@EnableConfigurationProperties(EnhancedLoggingProperties.class)
@ConditionalOnProperty(prefix = "spring.enhanced-logging", name = "enabled", havingValue = "true", matchIfMissing = true)
public class EnhancedLoggingAutoConfiguration {

    private final EnhancedLoggingProperties properties;

    public EnhancedLoggingAutoConfiguration(EnhancedLoggingProperties properties) {
        this.properties = properties;
    }

    /**
     * 创建日志格式化器
     *
     * @return 日志格式化器实例
     */
    @Bean
    @ConditionalOnMissingBean
    public LogFormatter logFormatter() {
        String format = properties.getFormat().toUpperCase();
        switch (format) {
            case "JSON":
                return new DefaultJsonLogFormatter();
            case "TEXT":
            default:
                return new DefaultTextLogFormatter();
        }
    }

    /**
     * 创建敏感字段脱敏处理器
     *
     * @return 敏感字段脱敏处理器实例
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "spring.enhanced-logging.sensitive", name = "enabled", havingValue = "true", matchIfMissing = true)
    public SensitiveFieldMasker sensitiveFieldMasker() {
        return new DefaultSensitiveFieldMasker(properties.getSensitive());
    }

    /**
     * 创建 MDC 注入器
     *
     * @return MDC 注入器实例
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "spring.enhanced-logging.mdc", name = "enabled", havingValue = "true", matchIfMissing = true)
    public MdcInjector mdcInjector() {
        return new MdcInjector(properties.getMdc());
    }

    /**
     * 创建日志限流器
     *
     * @return 日志限流器实例
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "spring.enhanced-logging.rate-limiter", name = "enabled", havingValue = "true", matchIfMissing = false)
    public LoggingRateLimiter loggingRateLimiter() {
        return new LoggingRateLimiter(properties.getRateLimiter());
    }

    /**
     * 创建控制台日志输出器
     *
     * @param logFormatter 日志格式化器
     * @return 控制台日志输出器实例
     */
    @Bean
    @ConditionalOnMissingBean
    public ConsoleLogWriter consoleLogWriter(LogFormatter logFormatter) {
        return new ConsoleLogWriter(logFormatter);
    }

    /**
     * 创建文件日志输出器
     *
     * @param logFormatter 日志格式化器
     * @return 文件日志输出器实例
     */
    @Bean
    @ConditionalOnMissingBean
    public FileLogWriter fileLogWriter(LogFormatter logFormatter) {
        return new FileLogWriter(properties.getFile(), logFormatter);
    }

    /**
     * 创建 HTTP 日志推送器
     *
     * @param logFormatter 日志格式化器
     * @return HTTP 日志推送器实例
     */
    @Bean
    @ConditionalOnMissingBean
    public HttpLogSender httpLogSender(LogFormatter logFormatter) {
        return new HttpLogSender(properties.getHttp(), logFormatter);
    }

    /**
     * 创建增强型日志核心入口类
     *
     * @param mdcInjector        MDC 注入器
     * @param sensitiveFieldMasker 敏感字段脱敏处理器
     * @param loggingRateLimiter  日志限流器
     * @param consoleLogWriter    控制台日志输出器
     * @param fileLogWriter       文件日志输出器
     * @param httpLogSender       HTTP 日志推送器
     * @return 增强型日志核心入口类实例
     */
    @Bean
    @ConditionalOnMissingBean
    public EnhancedLogger enhancedLogger(MdcInjector mdcInjector,
                                         SensitiveFieldMasker sensitiveFieldMasker,
                                         LoggingRateLimiter loggingRateLimiter,
                                         ConsoleLogWriter consoleLogWriter,
                                         FileLogWriter fileLogWriter,
                                         HttpLogSender httpLogSender) {
        return new EnhancedLogger(properties, mdcInjector, sensitiveFieldMasker, loggingRateLimiter,
                consoleLogWriter, fileLogWriter, httpLogSender);
    }

}
