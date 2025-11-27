package org.springframework.boot.starter.enhancedlogging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * 增强型日志核心入口类
 * <p>
 * 整合了多目标输出、MDC 自动注入、脱敏处理、限流等功能
 * </p>
 *
 * @author Spring Boot Starter Developer
 * @since 1.0.0
 */
public class EnhancedLogger {

    private static final Logger logger = LoggerFactory.getLogger(EnhancedLogger.class);

    private final EnhancedLoggingProperties properties;
    private final MdcInjector mdcInjector;
    private final SensitiveFieldMasker sensitiveFieldMasker;
    private final LoggingRateLimiter loggingRateLimiter;
    private final ConsoleLogWriter consoleLogWriter;
    private final FileLogWriter fileLogWriter;
    private final HttpLogSender httpLogSender;

    public EnhancedLogger(EnhancedLoggingProperties properties,
                          MdcInjector mdcInjector,
                          SensitiveFieldMasker sensitiveFieldMasker,
                          LoggingRateLimiter loggingRateLimiter,
                          ConsoleLogWriter consoleLogWriter,
                          FileLogWriter fileLogWriter,
                          HttpLogSender httpLogSender) {
        this.properties = properties;
        this.mdcInjector = mdcInjector;
        this.sensitiveFieldMasker = sensitiveFieldMasker;
        this.loggingRateLimiter = loggingRateLimiter;
        this.consoleLogWriter = consoleLogWriter;
        this.fileLogWriter = fileLogWriter;
        this.httpLogSender = httpLogSender;
    }

    /**
     * 输出 TRACE 级别的日志
     *
     * @param message 日志消息
     */
    public void trace(String message) {
        log("TRACE", message, null);
    }

    /**
     * 输出 DEBUG 级别的日志
     *
     * @param message 日志消息
     */
    public void debug(String message) {
        log("DEBUG", message, null);
    }

    /**
     * 输出 INFO 级别的日志
     *
     * @param message 日志消息
     */
    public void info(String message) {
        log("INFO", message, null);
    }

    /**
     * 输出 WARN 级别的日志
     *
     * @param message 日志消息
     */
    public void warn(String message) {
        log("WARN", message, null);
    }

    /**
     * 输出 ERROR 级别的日志
     *
     * @param message 日志消息
     */
    public void error(String message) {
        log("ERROR", message, null);
    }

    /**
     * 输出 ERROR 级别的日志，包含异常信息
     *
     * @param message   日志消息
     * @param throwable 异常信息
     */
    public void error(String message, Throwable throwable) {
        log("ERROR", message, throwable);
    }

    /**
     * 核心日志输出方法
     *
     * @param level     日志级别
     * @param message   原始日志消息
     * @param throwable 异常信息
     */
    private void log(String level, String message, Throwable throwable) {
        if (!properties.isEnabled()) {
            return;
        }

        // 检查限流
        if (!loggingRateLimiter.isAllowed()) {
            return;
        }

        // 注入 MDC 字段
        mdcInjector.injectDefaultFields();

        try {
            // 脱敏处理
            String maskedMessage = sensitiveFieldMasker.maskSensitiveFields(message);

            // 输出到各个目标
            List<LoggingOutputTarget> enabledTargets = properties.getEnabledTargets();
            if (enabledTargets.contains(LoggingOutputTarget.CONSOLE) && consoleLogWriter != null) {
                consoleLogWriter.write(level, maskedMessage, throwable);
            }
            if (enabledTargets.contains(LoggingOutputTarget.FILE) && fileLogWriter != null) {
                fileLogWriter.write(level, maskedMessage, throwable);
            }
            if (enabledTargets.contains(LoggingOutputTarget.HTTP) && httpLogSender != null) {
                httpLogSender.send(level, maskedMessage, throwable);
            }
        } finally {
            // 清除 MDC 字段
            mdcInjector.clear();
        }
    }

}
