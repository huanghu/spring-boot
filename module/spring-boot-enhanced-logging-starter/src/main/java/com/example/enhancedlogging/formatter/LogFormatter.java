package com.example.enhancedlogging.formatter;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 日志格式化器接口
 * 定义日志格式化的标准接口
 * 
 * @author Spring Boot Enhanced Logging Team
 * @version 1.0.0
 */
public interface LogFormatter {
    
    /**
     * 格式化日志消息
     * 
     * @param level 日志级别
     * @param loggerName 日志记录器名称
     * @param message 日志消息
     * @param mdc MDC上下文数据
     * @param timestamp 时间戳
     * @param threadName 线程名称
     * @param throwable 异常信息
     * @return 格式化后的日志字符串
     */
    String format(String level, String loggerName, String message, Map<String, String> mdc, 
                  LocalDateTime timestamp, String threadName, Throwable throwable);
    
    /**
     * 获取格式化器类型
     * 
     * @return 格式化器类型
     */
    String getFormatType();
    
    /**
     * 是否支持指定的格式类型
     * 
     * @param formatType 格式类型
     * @return 是否支持
     */
    boolean supports(String formatType);
}