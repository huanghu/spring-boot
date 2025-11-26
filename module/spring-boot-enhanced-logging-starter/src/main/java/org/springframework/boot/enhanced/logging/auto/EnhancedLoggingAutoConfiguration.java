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

package org.springframework.boot.enhanced.logging.auto;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import org.springframework.boot.enhanced.logging.EnhancedLogger;
import org.springframework.boot.enhanced.logging.EnhancedLoggingProperties;
import org.springframework.boot.enhanced.logging.formatter.DefaultJsonLogFormatter;
import org.springframework.boot.enhanced.logging.formatter.DefaultTextLogFormatter;
import org.springframework.boot.enhanced.logging.formatter.LogFormatter;
import org.springframework.boot.enhanced.logging.mdc.DefaultMdcInjector;
import org.springframework.boot.enhanced.logging.mdc.MdcInjector;
import org.springframework.boot.enhanced.logging.masker.DefaultSensitiveFieldMasker;
import org.springframework.boot.enhanced.logging.masker.SensitiveFieldMasker;
import org.springframework.boot.enhanced.logging.output.ConsoleLogWriter;
import org.springframework.boot.enhanced.logging.output.FileLogWriter;
import org.springframework.boot.enhanced.logging.output.HttpLogSender;
import org.springframework.boot.enhanced.logging.output.LogOutputter;
import org.springframework.boot.enhanced.logging.output.LoggingOutputTarget;
import org.springframework.boot.enhanced.logging.rate.DefaultLoggingRateLimiter;
import org.springframework.boot.enhanced.logging.rate.LoggingRateLimiter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 增强型日志系统自动配置类
 * 基于Spring Boot自动配置机制，自动装配所有组件
 *
 * @author <a href="mailto:huanghu@example.com">Huang Hu</a>
 * @since 1.0.0
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnClass(EnhancedLogger.class)
@ConditionalOnProperty(prefix = "spring.enhanced.logging", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(EnhancedLoggingProperties.class)
public class EnhancedLoggingAutoConfiguration {

    private static final Logger LOGGER = LoggerFactory.getLogger(EnhancedLoggingAutoConfiguration.class);

    @Autowired
    private EnhancedLoggingProperties properties;

    /**
     * 创建日志格式化器Bean
     * 根据配置选择JSON或文本格式
     *
     * @return 日志格式化器
     */
    @Bean
    @ConditionalOnMissingBean
    public LogFormatter logFormatter() {
        String outputFormat = properties.getOutputFormat();
        LOGGER.info("Creating LogFormatter with format: {}", outputFormat);

        if ("json".equalsIgnoreCase(outputFormat)) {
            DefaultJsonLogFormatter jsonFormatter = new DefaultJsonLogFormatter();
            jsonFormatter.setPrettyPrint(properties.isPrettyPrint());
            jsonFormatter.setIncludeMdcData(true);
            jsonFormatter.setIncludeStackTrace(true);
            return jsonFormatter;
        } else {
            DefaultTextLogFormatter textFormatter = new DefaultTextLogFormatter();
            textFormatter.setDateFormat(properties.getDateFormat());
            textFormatter.setIncludeMdcData(true);
            textFormatter.setIncludeStackTrace(true);
            textFormatter.setIncludeLoggerName(true);
            textFormatter.setIncludeThreadName(true);
            return textFormatter;
        }
    }

    /**
     * 创建MDC注入器Bean
     *
     * @return MDC注入器
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "spring.enhanced.logging.mdc", name = "enabled", havingValue = "true", matchIfMissing = true)
    public MdcInjector mdcInjector() {
        LOGGER.info("Creating MdcInjector");
        DefaultMdcInjector mdcInjector = new DefaultMdcInjector();
        
        // 配置默认字段
        mdcInjector.setIncludeRequestId(properties.getMdc().isIncludeRequestId());
        mdcInjector.setIncludeTimestamp(properties.getMdc().isIncludeTimestamp());
        mdcInjector.setIncludeThread(properties.getMdc().isIncludeThread());
        mdcInjector.setIncludeTraceId(properties.getMdc().isIncludeTraceId());
        mdcInjector.setIncludeSpanId(properties.getMdc().isIncludeSpanId());
        
        // 配置自定义字段
        if (!CollectionUtils.isEmpty(properties.getMdc().getCustomFields())) {
            properties.getMdc().getCustomFields().forEach(mdcInjector::addCustomField);
        }
        
        return mdcInjector;
    }

    /**
     * 创建敏感字段脱敏处理器Bean
     *
     * @return 敏感字段脱敏处理器
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "spring.enhanced.logging.masker", name = "enabled", havingValue = "true", matchIfMissing = true)
    public SensitiveFieldMasker sensitiveFieldMasker() {
        LOGGER.info("Creating SensitiveFieldMasker");
        DefaultSensitiveFieldMasker masker = new DefaultSensitiveFieldMasker();
        
        // 配置默认脱敏字段
        if (!CollectionUtils.isEmpty(properties.getMasker().getDefaultFields())) {
            properties.getMasker().getDefaultFields().forEach(field -> {
                masker.addMaskingRule(field, ".*", "***");
            });
        }
        
        // 配置自定义脱敏规则
        if (!CollectionUtils.isEmpty(properties.getMasker().getCustomRules())) {
            properties.getMasker().getCustomRules().forEach((field, rule) -> {
                masker.addMaskingRule(field, rule.getPattern(), rule.getReplacement());
            });
        }
        
        return masker;
    }

    /**
     * 创建日志限流器Bean
     *
     * @return 日志限流器
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "spring.enhanced.logging.rate", name = "enabled", havingValue = "true", matchIfMissing = false)
    public LoggingRateLimiter loggingRateLimiter() {
        LOGGER.info("Creating LoggingRateLimiter");
        DefaultLoggingRateLimiter rateLimiter = new DefaultLoggingRateLimiter();
        
        // 配置限流参数
        if (properties.getRate().getQps() > 0) {
            rateLimiter.setQps(properties.getRate().getQps());
        }
        if (properties.getRate().getSamplingRate() > 0 && properties.getRate().getSamplingRate() <= 1) {
            rateLimiter.setSamplingRate(properties.getRate().getSamplingRate());
        }
        
        return rateLimiter;
    }

    /**
     * 创建控制台日志输出器Bean
     *
     * @return 控制台日志输出器
     */
    @Bean
    @ConditionalOnMissingBean(name = "consoleLogOutputter")
    @ConditionalOnProperty(prefix = "spring.enhanced.logging", name = "output-targets", havingValue = "console", matchIfMissing = true)
    public LogOutputter consoleLogOutputter() {
        LOGGER.info("Creating ConsoleLogWriter");
        ConsoleLogWriter consoleWriter = new ConsoleLogWriter();
        consoleWriter.initialize(null); // 使用默认配置
        return consoleWriter;
    }

    /**
     * 创建文件日志输出器Bean
     *
     * @return 文件日志输出器
     */
    @Bean
    @ConditionalOnMissingBean(name = "fileLogOutputter")
    @ConditionalOnProperty(prefix = "spring.enhanced.logging", name = "output-targets", havingValue = "file")
    public LogOutputter fileLogOutputter() {
        LOGGER.info("Creating FileLogWriter");
        FileLogWriter fileWriter = new FileLogWriter();
        
        // 配置文件路径
        if (StringUtils.hasText(properties.getFilePath())) {
            fileWriter.setFilePath(properties.getFilePath());
        }
        
        fileWriter.initialize(null);
        return fileWriter;
    }

    /**
     * 创建HTTP日志输出器Bean
     *
     * @return HTTP日志输出器
     */
    @Bean
    @ConditionalOnMissingBean(name = "httpLogOutputter")
    @ConditionalOnProperty(prefix = "spring.enhanced.logging", name = "output-targets", havingValue = "http")
    public LogOutputter httpLogOutputter() {
        LOGGER.info("Creating HttpLogSender");
        
        if (!StringUtils.hasText(properties.getHttpEndpoint())) {
            throw new IllegalArgumentException("HTTP endpoint must be configured when using HTTP output target");
        }
        
        HttpLogSender httpSender = new HttpLogSender();
        var config = HttpLogSender.createConfig(properties.getHttpEndpoint());
        
        // 配置HTTP参数
        if (properties.getHttpConnectTimeout() > 0) {
            config.setProperty("connectTimeout", String.valueOf(properties.getHttpConnectTimeout()));
        }
        if (properties.getHttpReadTimeout() > 0) {
            config.setProperty("readTimeout", String.valueOf(properties.getHttpReadTimeout()));
        }
        if (StringUtils.hasText(properties.getHttpAuthorization())) {
            config.setProperty("authorization", properties.getHttpAuthorization());
        }
        
        httpSender.initialize(config);
        return httpSender;
    }

    /**
     * 创建日志输出器列表Bean
     * 收集所有已定义的日志输出器
     *
     * @param outputters 所有日志输出器Bean
     * @return 日志输出器列表
     */
    @Bean
    public List<LogOutputter> logOutputters(Map<String, LogOutputter> outputters) {
        LOGGER.info("Collecting LogOutputters: {}", outputters.keySet());
        return new ArrayList<>(outputters.values());
    }

    /**
     * 初始化增强型日志系统
     *
     * @param formatter 日志格式化器
     * @param mdcInjector MDC注入器
     * @param masker 脱敏处理器
     * @param rateLimiter 日志限流器
     * @param outputters 日志输出器列表
     */
    @Bean
    public EnhancedLoggerInitializer enhancedLoggerInitializer(
            LogFormatter formatter,
            @Lazy MdcInjector mdcInjector,
            @Lazy SensitiveFieldMasker masker,
            @Lazy LoggingRateLimiter rateLimiter,
            List<LogOutputter> outputters) {
        
        return new EnhancedLoggerInitializer(properties, formatter, mdcInjector, masker, rateLimiter, outputters);
    }

    /**
     * 增强型日志系统初始化器
     * 用于在Spring上下文初始化完成后初始化增强型日志系统
     */
    public static class EnhancedLoggerInitializer {

        private final EnhancedLoggingProperties properties;
        private final LogFormatter formatter;
        private final MdcInjector mdcInjector;
        private final SensitiveFieldMasker masker;
        private final LoggingRateLimiter rateLimiter;
        private final List<LogOutputter> outputters;

        public EnhancedLoggerInitializer(EnhancedLoggingProperties properties,
                                        LogFormatter formatter,
                                        MdcInjector mdcInjector,
                                        SensitiveFieldMasker masker,
                                        LoggingRateLimiter rateLimiter,
                                        List<LogOutputter> outputters) {
            this.properties = properties;
            this.formatter = formatter;
            this.mdcInjector = mdcInjector;
            this.masker = masker;
            this.rateLimiter = rateLimiter;
            this.outputters = outputters;
            
            // 初始化增强型日志系统
            initialize();
        }

        private void initialize() {
            LOGGER.info("Initializing Enhanced Logging System with {} outputters", outputters.size());
            
            // 初始化增强型日志系统
            EnhancedLogger.initialize(properties, formatter, mdcInjector, masker, rateLimiter, outputters);
            
            // 记录初始化信息
            String targets = outputters.stream()
                    .map(LogOutputter::getType)
                    .collect(Collectors.joining(", "));
            LOGGER.info("Enhanced Logging System initialized with targets: {}", targets);
        }
    }

    /**
     * 创建默认的增强型日志实例Bean
     *
     * @param formatter 日志格式化器
     * @param mdcInjector MDC注入器
     * @param masker 脱敏处理器
     * @param rateLimiter 日志限流器
     * @param outputters 日志输出器列表
     * @return 增强型日志实例
     */
    @Bean
    @ConditionalOnMissingBean
    public EnhancedLogger enhancedLogger(LogFormatter formatter,
                                        @Lazy MdcInjector mdcInjector,
                                        @Lazy SensitiveFieldMasker masker,
                                        @Lazy LoggingRateLimiter rateLimiter,
                                        List<LogOutputter> outputters) {
        
        EnhancedLogger logger = EnhancedLogger.getLogger("enhanced-logger");
        logger.setLogFormatter(formatter);
        logger.setMdcInjector(mdcInjector);
        logger.setSensitiveFieldMasker(masker);
        logger.setLoggingRateLimiter(rateLimiter);
        logger.setLogOutputters(outputters);
        
        return logger;
    }
}
