package org.springframework.boot.starter.enhancedlogging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * 默认 JSON 日志格式化实现
 * <p>
 * 将日志消息格式化为 JSON 字符串
 * </p>
 *
 * @author Spring Boot Starter Developer
 * @since 1.0.0
 */
public class DefaultJsonLogFormatter implements LogFormatter {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String format(String level, String message, Map<String, String> mdcFields, Throwable throwable) {
        Map<String, Object> logMap = new HashMap<>();
        logMap.put("timestamp", Instant.now().toString());
        logMap.put("level", level);
        logMap.put("message", message);
        logMap.put("thread", Thread.currentThread().getName());

        // 添加 MDC 字段
        if (mdcFields != null && !mdcFields.isEmpty()) {
            logMap.putAll(mdcFields);
        }

        // 添加异常信息
        if (throwable != null) {
            logMap.put("exception", throwable.getMessage());
            // 可以添加堆栈跟踪信息
        }

        try {
            return objectMapper.writeValueAsString(logMap);
        } catch (JsonProcessingException e) {
            // 如果 JSON 序列化失败，返回简单文本格式
            return String.format("{\"timestamp\":\"%s\",\"level\":\"%s\",\"message\":\"%s\",\"error\":\"JSON serialization failed: %s\"}",
                    Instant.now().toString(), level, message, e.getMessage());
        }
    }

}
