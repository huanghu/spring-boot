/*
 * Copyright 2023 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.boot.enhanced.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.event.Level;
import org.springframework.boot.enhanced.logging.formatter.LogFormatter;
import org.springframework.boot.enhanced.logging.mdc.MdcInjector;
import org.springframework.boot.enhanced.logging.masker.SensitiveFieldMasker;
import org.springframework.boot.enhanced.logging.output.LogOutputter;
import org.springframework.boot.enhanced.logging.rate.LoggingRateLimiter;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 增强型日志核心入口类
 * 提供统一的日志记录接口，整合MDC注入、脱敏、限流、格式化和多目标输出功能
 *
 * @author <a href="mailto:huanghu@example.com">Huang Hu</a>
 * @since 1.0.0
 */
public class EnhancedLogger {

    private static final Logger LOGGER = LoggerFactory.getLogger(EnhancedLogger.class);
    private static final AtomicBoolean INITIALIZED = new AtomicBoolean(false);

    private final String name;
    private final Logger delegate;

    // 组件依赖
    private LogFormatter logFormatter;
    private MdcInjector mdcInjector;
    private SensitiveFieldMasker sensitiveFieldMasker;
    private LoggingRateLimiter loggingRateLimiter;
    private List<LogOutputter> logOutputters = new CopyOnWriteArrayList<>();

    // 配置
    private boolean enabled = true;
    private boolean mdcEnabled = true;
    private boolean maskingEnabled = true;
    private boolean rateLimitingEnabled = true;

    /**
     * 私有构造函数，通过工厂方法创建实例
     *
     * @param name 日志名称
     */
    private EnhancedLogger(String name) {
        Assert.hasText(name, "Logger name must not be empty");
        this.name = name;
        this.delegate = LoggerFactory.getLogger(name);
    }

    /**
     * 获取指定名称的增强型日志实例
     *
     * @param name 日志名称
     * @return 增强型日志实例
     */
    public static EnhancedLogger getLogger(String name) {
        return new EnhancedLogger(name);
    }

    /**
     * 获取指定类的增强型日志实例
     *
     * @param clazz 类
     * @return 增强型日志实例
     */
    public static EnhancedLogger getLogger(Class<?> clazz) {
        Assert.notNull(clazz, "Class must not be null");
        return new EnhancedLogger(clazz.getName());
    }

    /**
     * 初始化增强型日志系统
     *
     * @param properties 配置属性
     * @param formatter 日志格式化器
     * @param mdcInjector MDC注入器
     * @param masker 脱敏处理器
     * @param rateLimiter 日志限流器
     * @param outputters 日志输出器列表
     */
    public static void initialize(EnhancedLoggingProperties properties,
                                 LogFormatter formatter,
                                 MdcInjector mdcInjector,
                                 SensitiveFieldMasker masker,
                                 LoggingRateLimiter rateLimiter,
                                 List<LogOutputter> outputters) {
        if (INITIALIZED.compareAndSet(false, true)) {
            LOGGER.info("Initializing Enhanced Logging System...");
            LOGGER.info("Enhanced logging enabled: {}", properties.isEnabled());
            LOGGER.info("Output format: {}", properties.getOutputFormat());
            LOGGER.info("Output targets: {}", properties.getOutputTargets());
            LOGGER.info("MDC enabled: {}", properties.getMdc().isEnabled());
            LOGGER.info("Masking enabled: {}", properties.getMasker().isEnabled());
            LOGGER.info("Rate limiting enabled: {}", properties.getRate().isEnabled());
            LOGGER.info("Enhanced Logging System initialized successfully");
        }
    }

    /**
     * 记录TRACE级别的日志
     *
     * @param message 日志消息
     */
    public void trace(String message) {
        log(Level.TRACE, message, null);
    }

    /**
     * 记录TRACE级别的日志
     *
     * @param message 日志消息
     * @param args 消息参数
     */
    public void trace(String message, Object... args) {
        log(Level.TRACE, String.format(message, args), null);
    }

    /**
     * 记录TRACE级别的日志
     *
     * @param message 日志消息
     * @param t 异常
     */
    public void trace(String message, Throwable t) {
        log(Level.TRACE, message, t);
    }

    /**
     * 记录DEBUG级别的日志
     *
     * @param message 日志消息
     */
    public void debug(String message) {
        log(Level.DEBUG, message, null);
    }

    /**
     * 记录DEBUG级别的日志
     *
     * @param message 日志消息
     * @param args 消息参数
     */
    public void debug(String message, Object... args) {
        log(Level.DEBUG, String.format(message, args), null);
    }

    /**
     * 记录DEBUG级别的日志
     *
     * @param message 日志消息
     * @param t 异常
     */
    public void debug(String message, Throwable t) {
        log(Level.DEBUG, message, t);
    }

    /**
     * 记录INFO级别的日志
     *
     * @param message 日志消息
     */
    public void info(String message) {
        log(Level.INFO, message, null);
    }

    /**
     * 记录INFO级别的日志
     *
     * @param message 日志消息
     * @param args 消息参数
     */
    public void info(String message, Object... args) {
        log(Level.INFO, String.format(message, args), null);
    }

    /**
     * 记录INFO级别的日志
     *
     * @param message 日志消息
     * @param t 异常
     */
    public void info(String message, Throwable t) {
        log(Level.INFO, message, t);
    }

    /**
     * 记录WARN级别的日志
     *
     * @param message 日志消息
     */
    public void warn(String message) {
        log(Level.WARN, message, null);
    }

    /**
     * 记录WARN级别的日志
     *
     * @param message 日志消息
     * @param args 消息参数
     */
    public void warn(String message, Object... args) {
        log(Level.WARN, String.format(message, args), null);
    }

    /**
     * 记录WARN级别的日志
     *
     * @param message 日志消息
     * @param t 异常
     */
    public void warn(String message, Throwable t) {
        log(Level.WARN, message, t);
    }

    /**
     * 记录ERROR级别的日志
     *
     * @param message 日志消息
     */
    public void error(String message) {
        log(Level.ERROR, message, null);
    }

    /**
     * 记录ERROR级别的日志
     *
     * @param message 日志消息
     * @param args 消息参数
     */
    public void error(String message, Object... args) {
        log(Level.ERROR, String.format(message, args), null);
    }

    /**
     * 记录ERROR级别的日志
     *
     * @param message 日志消息
     * @param t 异常
     */
    public void error(String message, Throwable t) {
        log(Level.ERROR, message, t);
    }

    /**
     * 记录指定级别的日志
     *
     * @param level 日志级别
     * @param message 日志消息
     * @param t 异常
     */
    private void log(Level level, String message, Throwable t) {
        if (!isEnabled() || !isLevelEnabled(level)) {
            return;
        }

        try {
            // 1. MDC注入
            if (mdcEnabled && mdcInjector != null) {
                mdcInjector.injectDefaultFields();
            }

            // 2. 脱敏处理
            String maskedMessage = message;
            if (maskingEnabled && sensitiveFieldMasker != null) {
                maskedMessage = sensitiveFieldMasker.mask(message);
            }

            // 3. 限流检查
            if (rateLimitingEnabled && loggingRateLimiter != null) {
                if (!loggingRateLimiter.isAllowed(level, maskedMessage, t)) {
                    return;
                }
            }

            // 4. 格式化日志
            String formattedMessage = maskedMessage;
            if (logFormatter != null) {
                if (t != null) {
                    formattedMessage = logFormatter.format(level, name, maskedMessage, t);
                } else {
                    formattedMessage = logFormatter.format(level, name, maskedMessage);
                }
            }

            // 5. 多目标输出
            if (!CollectionUtils.isEmpty(logOutputters)) {
                for (LogOutputter outputter : logOutputters) {
                    if (outputter.isAvailable()) {
                        if (t != null) {
                            outputter.output(level, maskedMessage, formattedMessage, t);
                        } else {
                            outputter.output(level, maskedMessage, formattedMessage);
                        }
                    }
                }
            }

            // 6. 委托给原始日志系统
            logToDelegate(level, maskedMessage, t);

        } catch (Exception e) {
            LOGGER.error("Failed to process enhanced log: {}", e.getMessage(), e);
            // 确保即使增强日志处理失败，也能记录原始日志
            logToDelegate(level, message, t);
        } finally {
            // 清理MDC
            if (mdcEnabled && mdcInjector != null) {
                mdcInjector.clearAllFields();
            }
        }
    }

    /**
     * 将日志记录到原始日志系统
     *
     * @param level 日志级别
     * @param message 日志消息
     * @param t 异常
     */
    private void logToDelegate(Level level, String message, Throwable t) {
        switch (level) {
            case TRACE:
                if (t != null) {
                    delegate.trace(message, t);
                } else {
                    delegate.trace(message);
                }
                break;
            case DEBUG:
                if (t != null) {
                    delegate.debug(message, t);
                } else {
                    delegate.debug(message);
                }
                break;
            case INFO:
                if (t != null) {
                    delegate.info(message, t);
                } else {
                    delegate.info(message);
                }
                break;
            case WARN:
                if (t != null) {
                    delegate.warn(message, t);
                } else {
                    delegate.warn(message);
                }
                break;
            case ERROR:
                if (t != null) {
                    delegate.error(message, t);
                } else {
                    delegate.error(message);
                }
                break;
            default:
                if (t != null) {
                    delegate.info(message, t);
                } else {
                    delegate.info(message);
                }
        }
    }

    /**
     * 检查指定级别是否启用
     *
     * @param level 日志级别
     * @return 是否启用
     */
    private boolean isLevelEnabled(Level level) {
        switch (level) {
            case TRACE:
                return delegate.isTraceEnabled();
            case DEBUG:
                return delegate.isDebugEnabled();
            case INFO:
                return delegate.isInfoEnabled();
            case WARN:
                return delegate.isWarnEnabled();
            case ERROR:
                return delegate.isErrorEnabled();
            default:
                return false;
        }
    }

    // Getters and Setters
    public String getName() {
        return name;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isMdcEnabled() {
        return mdcEnabled;
    }

    public void setMdcEnabled(boolean mdcEnabled) {
        this.mdcEnabled = mdcEnabled;
    }

    public boolean isMaskingEnabled() {
        return maskingEnabled;
    }

    public void setMaskingEnabled(boolean maskingEnabled) {
        this.maskingEnabled = maskingEnabled;
    }

    public boolean isRateLimitingEnabled() {
        return rateLimitingEnabled;
    }

    public void setRateLimitingEnabled(boolean rateLimitingEnabled) {
        this.rateLimitingEnabled = rateLimitingEnabled;
    }

    public LogFormatter getLogFormatter() {
        return logFormatter;
    }

    public void setLogFormatter(LogFormatter logFormatter) {
        this.logFormatter = logFormatter;
    }

    public MdcInjector getMdcInjector() {
        return mdcInjector;
    }

    public void setMdcInjector(MdcInjector mdcInjector) {
        this.mdcInjector = mdcInjector;
    }

    public SensitiveFieldMasker getSensitiveFieldMasker() {
        return sensitiveFieldMasker;
    }

    public void setSensitiveFieldMasker(SensitiveFieldMasker sensitiveFieldMasker) {
        this.sensitiveFieldMasker = sensitiveFieldMasker;
    }

    public LoggingRateLimiter getLoggingRateLimiter() {
        return loggingRateLimiter;
    }

    public void setLoggingRateLimiter(LoggingRateLimiter loggingRateLimiter) {
        this.loggingRateLimiter = loggingRateLimiter;
    }

    public List<LogOutputter> getLogOutputters() {
        return Collections.unmodifiableList(logOutputters);
    }

    public void setLogOutputters(List<LogOutputter> logOutputters) {
        Assert.notNull(logOutputters, "Log outputters must not be null");
        this.logOutputters.clear();
        this.logOutputters.addAll(logOutputters);
    }

    public void addLogOutputter(LogOutputter outputter) {
        Assert.notNull(outputter, "Log outputter must not be null");
        this.logOutputters.add(outputter);
    }

    public void removeLogOutputter(LogOutputter outputter) {
        Assert.notNull(outputter, "Log outputter must not be null");
        this.logOutputters.remove(outputter);
    }

    /**
     * 检查增强型日志系统是否已初始化
     *
     * @return 是否已初始化
     */
    public static boolean isInitialized() {
        return INITIALIZED.get();
    }

    /**
     * 关闭增强型日志系统
     */
    public static void shutdown() {
        if (INITIALIZED.compareAndSet(true, false)) {
            LOGGER.info("Shutting down Enhanced Logging System...");
            // 这里可以添加关闭资源的逻辑
            LOGGER.info("Enhanced Logging System shut down successfully");
        }
    }

    @Override
    public String toString() {
        return "EnhancedLogger{" +
               "name='" + name + '\'' +
               ", enabled=" + enabled +
               ", mdcEnabled=" + mdcEnabled +
               ", maskingEnabled=" + maskingEnabled +
               ", rateLimitingEnabled=" + rateLimitingEnabled +
               ", logFormatter=" + logFormatter +
               ", mdcInjector=" + mdcInjector +
               ", sensitiveFieldMasker=" + sensitiveFieldMasker +
               ", loggingRateLimiter=" + loggingRateLimiter +
               ", logOutputters.size=" + logOutputters.size() +
               '}';
    }
}
