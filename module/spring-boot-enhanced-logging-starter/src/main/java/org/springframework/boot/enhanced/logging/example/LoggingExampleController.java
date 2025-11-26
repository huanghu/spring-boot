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

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.boot.enhanced.logging.EnhancedLogger;

import java.util.HashMap;
import java.util.Map;

/**
 * 增强型日志使用示例Controller
 * 展示如何在Spring Boot应用中使用增强型日志系统
 *
 * @author <a href="mailto:huanghu@example.com">Huang Hu</a>
 * @since 1.0.0
 */
@RestController
public class LoggingExampleController {

    // 使用增强型日志
    private final EnhancedLogger logger = EnhancedLogger.getLogger(LoggingExampleController.class);

    @Autowired
    private EnhancedLogger enhancedLogger; // 也可以通过依赖注入获取

    /**
     * 测试基本日志功能
     */
    @GetMapping("/test-basic-logging")
    public Map<String, String> testBasicLogging() {
        logger.trace("This is a TRACE level log message");
        logger.debug("This is a DEBUG level log message");
        logger.info("This is an INFO level log message");
        logger.warn("This is a WARN level log message");
        logger.error("This is an ERROR level log message");

        Map<String, String> result = new HashMap<>();
        result.put("status", "success");
        result.put("message", "Basic logging test completed");
        return result;
    }

    /**
     * 测试带参数的日志
     */
    @GetMapping("/test-parameter-logging")
    public Map<String, String> testParameterLogging(@RequestParam String name, @RequestParam int age) {
        logger.info("Received request with name: {} and age: {}", name, age);
        
        // 测试脱敏功能
        String sensitiveData = "User info: {\"name\":\"" + name + "\", \"age\":" + age + ", \"password\":\"secret123\", \"phone\":\"13800138000\"}";
        logger.info("Sensitive data before masking: {}", sensitiveData);
        
        // 脱敏后的数据会在日志中自动处理
        logger.info("Processing user data: {}", sensitiveData);

        Map<String, String> result = new HashMap<>();
        result.put("status", "success");
        result.put("message", "Parameter logging test completed");
        return result;
    }

    /**
     * 测试异常日志
     */
    @GetMapping("/test-exception-logging")
    public Map<String, String> testExceptionLogging() {
        try {
            int result = 10 / 0; // 故意制造异常
            return Map.of("status", "success", "result", String.valueOf(result));
        } catch (Exception e) {
            logger.error("An error occurred while processing request", e);
            
            Map<String, String> result = new HashMap<>();
            result.put("status", "error");
            result.put("message", "Exception occurred: " + e.getMessage());
            return result;
        }
    }

    /**
     * 测试MDC功能
     */
    @GetMapping("/test-mdc-logging")
    public Map<String, String> testMdcLogging() {
        // MDC数据会自动注入到日志中
        logger.info("Testing MDC logging");
        
        // 手动添加一些MDC字段
        if (logger.getMdcInjector() != null) {
            logger.getMdcInjector().addCustomField("customField", "customValue");
            logger.getMdcInjector().addCustomField("requestPath", "/test-mdc-logging");
        }
        
        logger.info("MDC fields added");

        Map<String, String> result = new HashMap<>();
        result.put("status", "success");
        result.put("message", "MDC logging test completed");
        return result;
    }

    /**
     * 测试限流功能
     */
    @GetMapping("/test-rate-limiting")
    public Map<String, String> testRateLimiting() {
        // 连续记录多条日志，测试限流效果
        for (int i = 0; i < 20; i++) {
            logger.info("Rate limiting test log entry: {}", i + 1);
        }

        Map<String, String> result = new HashMap<>();
        result.put("status", "success");
        result.put("message", "Rate limiting test completed");
        return result;
    }

    /**
     * 获取日志系统状态
     */
    @GetMapping("/log-status")
    public Map<String, Object> getLogStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("initialized", EnhancedLogger.isInitialized());
        status.put("logger", logger.toString());
        
        if (logger.getLoggingRateLimiter() != null) {
            status.put("rateLimiterStats", logger.getLoggingRateLimiter().getStats());
        }
        
        if (logger.getLogOutputters() != null) {
            status.put("outputtersCount", logger.getLogOutputters().size());
            status.put("outputters", logger.getLogOutputters().stream()
                    .map(outputter -> outputter.getType() + " (available: " + outputter.isAvailable() + ")")
                    .toList());
        }

        return status;
    }
}
