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

package org.springframework.boot.enhanced.logging.example;

import org.springframework.boot.enhanced.logging.EnhancedLogger;
import org.springframework.boot.enhanced.logging.EnhancedLoggingProperties;
import org.springframework.boot.enhanced.logging.formatter.DefaultJsonLogFormatter;
import org.springframework.boot.enhanced.logging.mdc.DefaultMdcInjector;
import org.springframework.boot.enhanced.logging.masker.DefaultSensitiveFieldMasker;
import org.springframework.boot.enhanced.logging.output.ConsoleLogWriter;
import org.springframework.boot.enhanced.logging.output.FileLogWriter;
import org.springframework.boot.enhanced.logging.rate.DefaultLoggingRateLimiter;

import java.util.ArrayList;
import java.util.List;

/**
 * 独立应用日志使用示例
 * 展示如何在非Spring环境中使用增强型日志系统
 *
 * @author <a href="mailto:huanghu@example.com">Huang Hu</a>
 * @since 1.0.0
 */
public class StandaloneLoggingExample {

    public static void main(String[] args) {
        // 初始化增强型日志系统
        initializeEnhancedLogging();
        
        // 获取增强型日志实例
        EnhancedLogger logger = EnhancedLogger.getLogger(StandaloneLoggingExample.class);
        
        // 测试基本日志功能
        testBasicLogging(logger);
        
        // 测试脱敏功能
        testMasking(logger);
        
        // 测试MDC功能
        testMdc(logger);
        
        // 测试异常日志
        testExceptionLogging(logger);
        
        // 测试限流功能
        testRateLimiting(logger);
        
        // 关闭日志系统
        EnhancedLogger.shutdown();
        
        System.out.println("Standalone logging example completed successfully!");
    }

    /**
     * 初始化增强型日志系统
     */
    private static void initializeEnhancedLogging() {
        // 创建配置
        EnhancedLoggingProperties properties = new EnhancedLoggingProperties();
        properties.setEnabled(true);
        properties.setOutputFormat("json");
        properties.setPrettyPrint(true);
        properties.setDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        
        // 创建组件
        DefaultJsonLogFormatter formatter = new DefaultJsonLogFormatter();
        formatter.setPrettyPrint(true);
        formatter.setIncludeMdcData(true);
        formatter.setIncludeStackTrace(true);
        
        DefaultMdcInjector mdcInjector = new DefaultMdcInjector();
        mdcInjector.setIncludeRequestId(true);
        mdcInjector.setIncludeTimestamp(true);
        mdcInjector.setIncludeThread(true);
        mdcInjector.addCustomField("application", "standalone-example");
        mdcInjector.addCustomField("environment", "development");
        
        DefaultSensitiveFieldMasker masker = new DefaultSensitiveFieldMasker();
        masker.addMaskingRule("password", ".*", "***");
        masker.addMaskingRule("phone", "\\d{11}", "***-****-****");
        masker.addMaskingRule("email", "[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}", "***@***");
        
        DefaultLoggingRateLimiter rateLimiter = new DefaultLoggingRateLimiter();
        rateLimiter.setQps(10); // 限制为每秒10条日志
        
        // 创建输出器
        ConsoleLogWriter consoleWriter = new ConsoleLogWriter();
        consoleWriter.initialize(null);
        
        FileLogWriter fileWriter = new FileLogWriter();
        fileWriter.setFilePath("logs/standalone-example.log");
        fileWriter.setMaxFileSize(5 * 1024 * 1024); // 5MB
        fileWriter.setMaxBackupIndex(3);
        fileWriter.initialize(null);
        
        List outputters = new ArrayList();
        outputters.add(consoleWriter);
        outputters.add(fileWriter);
        
        // 初始化增强型日志系统
        EnhancedLogger.initialize(properties, formatter, mdcInjector, masker, rateLimiter, outputters);
        
        System.out.println("Enhanced logging system initialized successfully!");
    }

    /**
     * 测试基本日志功能
     */
    private static void testBasicLogging(EnhancedLogger logger) {
        System.out.println("\n=== Testing basic logging ===");
        
        logger.trace("This is a TRACE level log message");
        logger.debug("This is a DEBUG level log message");
        logger.info("This is an INFO level log message");
        logger.warn("This is a WARN level log message");
        logger.error("This is an ERROR level log message");
        
        // 带参数的日志
        String user = "testuser";
        int age = 30;
        logger.info("User {} is {} years old", user, age);
    }

    /**
     * 测试脱敏功能
     */
    private static void testMasking(EnhancedLogger logger) {
        System.out.println("\n=== Testing masking ===");
        
        // 测试敏感数据脱敏
        String sensitiveData = "User login: {\"username\":\"testuser\", \"password\":\"secret123\", \"phone\":\"13800138000\", \"email\":\"test@example.com\"}";
        logger.info("Sensitive data: {}", sensitiveData);
        
        // 测试信用卡号脱敏
        String creditCard = "Credit card: 4111-1111-1111-1111";
        logger.info("Payment info: {}", creditCard);
    }

    /**
     * 测试MDC功能
     */
    private static void testMdc(EnhancedLogger logger) {
        System.out.println("\n=== Testing MDC ===");
        
        // MDC数据会自动注入
        logger.info("MDC test - default fields");
        
        // 手动添加MDC字段
        if (logger.getMdcInjector() != null) {
            logger.getMdcInjector().addCustomField("transactionId", "txn_123456");
            logger.getMdcInjector().addCustomField("operation", "test");
        }
        
        logger.info("MDC test - with custom fields");
        
        // 清理MDC字段
        if (logger.getMdcInjector() != null) {
            logger.getMdcInjector().removeCustomField("transactionId");
        }
        
        logger.info("MDC test - after removing transactionId");
    }

    /**
     * 测试异常日志
     */
    private static void testExceptionLogging(EnhancedLogger logger) {
        System.out.println("\n=== Testing exception logging ===");
        
        try {
            // 故意制造一个异常
            String nullString = null;
            nullString.length();
        } catch (Exception e) {
            logger.error("An exception occurred during processing", e);
        }
        
        // 测试带自定义消息的异常
        try {
            int result = 10 / 0;
        } catch (ArithmeticException e) {
            logger.error("Division by zero error occurred while calculating result", e);
        }
    }

    /**
     * 测试限流功能
     */
    private static void testRateLimiting(EnhancedLogger logger) {
        System.out.println("\n=== Testing rate limiting ===");
        
        // 连续记录20条日志，测试限流效果
        long startTime = System.currentTimeMillis();
        
        for (int i = 0; i < 20; i++) {
            logger.info("Rate limiting test - log entry: {}", i + 1);
            
            // 短暂延迟，避免日志太密集
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        
        long endTime = System.currentTimeMillis();
        
        // 查看限流统计
        if (logger.getLoggingRateLimiter() != null) {
            var stats = logger.getLoggingRateLimiter().getStats();
            System.out.printf("Rate limiting stats - Total logs: %d, Allowed: %d, Denied: %d, Time: %dms%n",
                    stats.getTotalLogs(), stats.getAllowedLogs(), stats.getDeniedLogs(), (endTime - startTime));
        }
    }
}
