package com.example.enhancedlogging.formatter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * 文本日志格式化器实现
 * 将日志格式化为传统的文本格式
 * 
 * @author Spring Boot Enhanced Logging Team
 * @version 1.0.0
 */
public class DefaultTextLogFormatter implements LogFormatter {
    
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
    
    @Override
    public String format(String level, String loggerName, String message, Map<String, String> mdc, 
                      LocalDateTime timestamp, String threadName, Throwable throwable) {
        StringBuilder sb = new StringBuilder();
        
        // 时间戳
        sb.append("[").append(timestamp.format(DATE_TIME_FORMATTER)).append("] ");
        
        // 日志级别
        sb.append("[").append(padRight(level, 5)).append("] ");
        
        // 线程名
        sb.append("[").append(threadName).append("] ");
        
        // Logger名称
        sb.append("[").append(loggerName).append("] ");
        
        // MDC信息
        if (mdc != null && !mdc.isEmpty()) {
            sb.append("{");
            boolean first = true;
            for (Map.Entry<String, String> entry : mdc.entrySet()) {
                if (!first) {
                    sb.append(", ");
                }
                sb.append(entry.getKey()).append("=").append(entry.getValue());
                first = false;
            }
            sb.append("} ");
        }
        
        // 消息
        sb.append(message);
        
        // 异常信息
        if (throwable != null) {
            sb.append("\n").append(formatThrowable(throwable));
        }
        
        return sb.toString();
    }
    
    @Override
    public String getFormatType() {
        return "text";
    }
    
    @Override
    public boolean supports(String formatType) {
        return "text".equalsIgnoreCase(formatType) || "plain".equalsIgnoreCase(formatType);
    }
    
    /**
     * 右填充字符串到指定长度
     * 
     * @param str 原始字符串
     * @param length 目标长度
     * @return 填充后的字符串
     */
    private String padRight(String str, int length) {
        if (str.length() >= length) {
            return str;
        }
        StringBuilder sb = new StringBuilder(str);
        while (sb.length() < length) {
            sb.append(' ');
        }
        return sb.toString();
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