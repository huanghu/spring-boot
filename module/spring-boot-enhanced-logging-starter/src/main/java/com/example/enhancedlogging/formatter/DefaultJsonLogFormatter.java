package com.example.enhancedlogging.formatter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * JSON日志格式化器实现
 * 将日志格式化为JSON格式
 * 
 * @author Spring Boot Enhanced Logging Team
 * @version 1.0.0
 */
public class DefaultJsonLogFormatter implements LogFormatter {
    
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private final ObjectMapper objectMapper;
    
    public DefaultJsonLogFormatter() {
        this.objectMapper = new ObjectMapper();
    }
    
    @Override
    public String format(String level, String loggerName, String message, Map<String, String> mdc, 
                        LocalDateTime timestamp, String threadName, Throwable throwable) {
        try {
            ObjectNode jsonNode = objectMapper.createObjectNode();
            
            // 基础字段
            jsonNode.put("timestamp", timestamp.format(DATE_TIME_FORMATTER));
            jsonNode.put("level", level);
            jsonNode.put("logger", loggerName);
            jsonNode.put("message", message);
            jsonNode.put("thread", threadName);
            
            // MDC字段
            if (mdc != null && !mdc.isEmpty()) {
                ObjectNode mdcNode = objectMapper.createObjectNode();
                mdc.forEach(mdcNode::put);
                jsonNode.set("mdc", mdcNode);
            }
            
            // 异常信息
            if (throwable != null) {
                jsonNode.put("exception", formatThrowable(throwable));
            }
            
            return objectMapper.writeValueAsString(jsonNode);
        } catch (Exception e) {
            // 如果JSON格式化失败，返回简单的字符串格式
            return String.format("{\"timestamp\":\"%s\",\"level\":\"%s\",\"message\":\"%s\",\"error\":\"Failed to format as JSON\"}",
                    timestamp.format(DATE_TIME_FORMATTER), level, message);
        }
    }
    
    @Override
    public String getFormatType() {
        return "json";
    }
    
    @Override
    public boolean supports(String formatType) {
        return "json".equalsIgnoreCase(formatType);
    }
    
    /**
     * 格式化异常信息
     * 
     * @param throwable 异常对象
     * @return 格式化后的异常字符串
     */
    private String formatThrowable(Throwable throwable) {
        StringBuilder sb = new StringBuilder();
        sb.append(throwable.getClass().getName()).append(": ").append(throwable.getMessage()).append("\n");
        
        for (StackTraceElement element : throwable.getStackTrace()) {
            sb.append("\tat ").append(element.toString()).append("\n");
        }
        
        return sb.toString();
    }
}