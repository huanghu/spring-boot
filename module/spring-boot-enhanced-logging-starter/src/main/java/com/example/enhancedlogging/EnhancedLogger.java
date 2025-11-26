package com.example.enhancedlogging;

import com.example.enhancedlogging.config.EnhancedLoggingProperties;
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
import org.slf4j.MDC;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 增强型日志器
 * Spring Boot增强日志子系统的核心入口类
 * 
 * @author Spring Boot Enhanced Logging Team
 * @version 1.0.0
 */
public class EnhancedLogger {
    
    private static final Logger logger = LoggerFactory.getLogger(EnhancedLogger.class);
    private static final Map<String, EnhancedLogger> loggerCache = new ConcurrentHashMap<>();
    
    private final String name;
    private final EnhancedLoggingProperties properties;
    private final MdcInjector mdcInjector;
    private final LoggingRateLimiter rateLimiter;
    private final SensitiveFieldMasker masker;
    
    // 输出目标
    private final ConsoleLogWriter consoleLogWriter;
    private final FileLogWriter fileLogWriter;
    private final HttpLogSender httpLogSender;
    
    // 格式化器
    private final LogFormatter consoleFormatter;
    private final LogFormatter fileFormatter;
    private final LogFormatter httpFormatter;
    
    /**
     * 私有构造函数
     * 
     * @param name Logger名称
     * @param properties 配置属性
     */
    private EnhancedLogger(String name, EnhancedLoggingProperties properties) {
        this.name = name;
        this.properties = properties;
        
        // 初始化MDC注入器
        this.mdcInjector = new MdcInjector(
            properties.getMdc().isAutoInjectRequestId(),
            properties.getMdc().isAutoInjectTraceId(),
            properties.getMdc().getCustomFields()
        );
        
        // 初始化限流器
        this.rateLimiter = new LoggingRateLimiter(
            properties.getRateLimit().isEnabled(),
            properties.getRateLimit().getMaxQps(),
            properties.getRateLimit().getSamplingRate(),
            properties.getRateLimit().isResetOnNewSecond()
        );
        
        // 初始化脱敏器
        this.masker = new DefaultSensitiveFieldMasker(properties.getMasking().getFields());
        
        // 初始化格式化器
        this.consoleFormatter = createFormatter(properties.getConsole().getFormat());
        this.fileFormatter = createFormatter(properties.getFile().getFormat());
        this.httpFormatter = createFormatter(properties.getHttp().getFormat());
        
        // 初始化输出目标
        this.consoleLogWriter = createConsoleLogWriter();
        this.fileLogWriter = createFileLogWriter();
        this.httpLogSender = createHttpLogSender();
        
        logger.debug("EnhancedLogger initialized - name: {}, properties: {}", name, properties);
    }
    
    /**
     * 获取增强日志器实例
     * 
     * @param clazz 类
     * @return 增强日志器实例
     */
    public static EnhancedLogger getLogger(Class<?> clazz) {
        return getLogger(clazz.getName());
    }
    
    /**
     * 获取增强日志器实例
     * 
     * @param name Logger名称
     * @return 增强日志器实例
     */
    public static EnhancedLogger getLogger(String name) {
        return loggerCache.computeIfAbsent(name, k -> {
            EnhancedLoggingProperties properties = getDefaultProperties();
            return new EnhancedLogger(k, properties);
        });
    }
    
    /**
     * 获取增强日志器实例（带配置）
     * 
     * @param name Logger名称
     * @param properties 配置属性
     * @return 增强日志器实例
     */
    public static EnhancedLogger getLogger(String name, EnhancedLoggingProperties properties) {
        String cacheKey = name + "_" + properties.hashCode();
        return loggerCache.computeIfAbsent(cacheKey, k -> new EnhancedLogger(name, properties));
    }
    
    /**
     * 记录DEBUG级别日志
     * 
     * @param message 日志消息
     */
    public void debug(String message) {
        log("DEBUG", message, null);
    }
    
    /**
     * 记录DEBUG级别日志（带异常）
     * 
     * @param message 日志消息
     * @param throwable 异常
     */
    public void debug(String message, Throwable throwable) {
        log("DEBUG", message, throwable);
    }
    
    /**
     * 记录INFO级别日志
     * 
     * @param message 日志消息
     */
    public void info(String message) {
        log("INFO", message, null);
    }
    
    /**
     * 记录INFO级别日志（带异常）
     * 
     * @param message 日志消息
     * @param throwable 异常
     */
    public void info(String message, Throwable throwable) {
        log("INFO", message, throwable);
    }
    
    /**
     * 记录WARN级别日志
     * 
     * @param message 日志消息
     */
    public void warn(String message) {
        log("WARN", message, null);
    }
    
    /**
     * 记录WARN级别日志（带异常）
     * 
     * @param message 日志消息
     * @param throwable 异常
     */
    public void warn(String message, Throwable throwable) {
        log("WARN", message, throwable);
    }
    
    /**
     * 记录ERROR级别日志
     * 
     * @param message 日志消息
     */
    public void error(String message) {
        log("ERROR", message, null);
    }
    
    /**
     * 记录ERROR级别日志（带异常）
     * 
     * @param message 日志消息
     * @param throwable 异常
     */
    public void error(String message, Throwable throwable) {
        log("ERROR", message, throwable);
    }
    
    /**
     * 记录日志的核心方法
     * 
     * @param level 日志级别
     * @param message 日志消息
     * @param throwable 异常
     */
    private void log(String level, String message, Throwable throwable) {
        try {
            // 检查限流
            if (!rateLimiter.allowLog()) {
                return;
            }
            
            // 注入MDC信息
            mdcInjector.injectBasicInfo();
            
            // 脱敏处理
            String maskedMessage = masker.mask(message);
            
            // 获取MDC上下文
            Map<String, String> mdcContext = MDC.getCopyOfContextMap();
            
            // 输出到各个目标
            outputToTargets(level, maskedMessage, throwable, mdcContext);
            
        } catch (Exception e) {
            logger.error("Failed to log message", e);
        } finally {
            // 清理MDC（可选）
            if (properties.getMdc().isClearAfterLog()) {
                mdcInjector.clear();
            }
        }
    }
    
    /**
     * 输出到各个目标
     * 
     * @param level 日志级别
     * @param message 日志消息
     * @param throwable 异常
     * @param mdcContext MDC上下文
     */
    private void outputToTargets(String level, String message, Throwable throwable, Map<String, String> mdcContext) {
        // 控制台输出
        if (properties.getConsole().isEnabled()) {
            consoleLogWriter.writeLog(level, name, message, throwable, mdcContext);
        }
        
        // 文件输出
        if (properties.getFile().isEnabled()) {
            fileLogWriter.writeLog(level, name, message, throwable, mdcContext);
        }
        
        // HTTP输出
        if (properties.getHttp().isEnabled()) {
            httpLogSender.sendLog(level, name, message, throwable, mdcContext);
        }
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
     * 创建控制台日志写入器
     * 
     * @return 控制台日志写入器
     */
    private ConsoleLogWriter createConsoleLogWriter() {
        return new ConsoleLogWriter(
            consoleFormatter,
            properties.getConsole().isUseColor(),
            properties.getConsole().isUseErrorStreamForErrors()
        );
    }
    
    /**
     * 创建文件日志写入器
     * 
     * @return 文件日志写入器
     */
    private FileLogWriter createFileLogWriter() {
        return new FileLogWriter(
            properties.getFile().getPath(),
            properties.getFile().getPrefix(),
            properties.getFile().isDailyRolling(),
            fileFormatter
        );
    }
    
    /**
     * 创建HTTP日志发送器
     * 
     * @return HTTP日志发送器
     */
    private HttpLogSender createHttpLogSender() {
        return new HttpLogSender(
            properties.getHttp().getEndpoint(),
            properties.getHttp().getApiKey(),
            properties.getHttp().getTimeout(),
            properties.getHttp().getRetryCount(),
            properties.getHttp().isAsync(),
            httpFormatter
        );
    }
    
    /**
     * 获取默认配置
     * 
     * @return 默认配置属性
     */
    private static EnhancedLoggingProperties getDefaultProperties() {
        // 这里简化处理，实际使用时应该从Spring容器中获取
        return new EnhancedLoggingProperties();
    }
    
    /**
     * 获取Logger名称
     * 
     * @return Logger名称
     */
    public String getName() {
        return name;
    }
    
    /**
     * 获取MDC注入器
     * 
     * @return MDC注入器
     */
    public MdcInjector getMdcInjector() {
        return mdcInjector;
    }
    
    /**
     * 获取限流器
     * 
     * @return 限流器
     */
    public LoggingRateLimiter getRateLimiter() {
        return rateLimiter;
    }
    
    /**
     * 关闭增强日志器
     */
    public void close() {
        if (fileLogWriter != null) {
            fileLogWriter.close();
        }
        if (httpLogSender != null) {
            httpLogSender.shutdown();
        }
        logger.debug("EnhancedLogger closed - name: {}", name);
    }
}