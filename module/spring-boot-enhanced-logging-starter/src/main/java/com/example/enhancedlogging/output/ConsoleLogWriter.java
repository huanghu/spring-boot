package com.example.enhancedlogging.output;

import com.example.enhancedlogging.formatter.LogFormatter;
import com.example.enhancedlogging.formatter.DefaultTextLogFormatter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.PrintStream;
import java.util.Map;

/**
 * 控制台日志写入器
 * 负责将日志输出到控制台
 * 
 * @author Spring Boot Enhanced Logging Team
 * @version 1.0.0
 */
public class ConsoleLogWriter {
    
    private static final Logger logger = LoggerFactory.getLogger(ConsoleLogWriter.class);
    
    private final LogFormatter formatter;
    private final PrintStream outputStream;
    private final boolean useColor;
    private final boolean useErrorStreamForErrors;
    
    // ANSI颜色代码
    private static final String RESET = "\u001B[0m";
    private static final String RED = "\u001B[31m";
    private static final String YELLOW = "\u001B[33m";
    private static final String BLUE = "\u001B[34m";
    private static final String GREEN = "\u001B[32m";
    private static final String CYAN = "\u001B[36m";
    private static final String PURPLE = "\u001B[35m";
    
    /**
     * 构造函数
     * 
     * @param formatter 日志格式化器
     * @param useColor 是否使用颜色
     * @param useErrorStreamForErrors 错误级别日志是否使用错误输出流
     */
    public ConsoleLogWriter(LogFormatter formatter, boolean useColor, boolean useErrorStreamForErrors) {
        this.formatter = formatter != null ? formatter : new DefaultTextLogFormatter();
        this.outputStream = System.out;
        this.useColor = useColor;
        this.useErrorStreamForErrors = useErrorStreamForErrors;
        
        logger.info("ConsoleLogWriter initialized - useColor: {}, useErrorStreamForErrors: {}",
                useColor, useErrorStreamForErrors);
    }
    
    /**
     * 写入日志
     * 
     * @param logLevel 日志级别
     * @param loggerName Logger名称
     * @param message 日志消息
     * @param throwable 异常信息
     * @param mdcContext MDC上下文
     */
    public void writeLog(String logLevel, String loggerName, String message, 
                        Throwable throwable, Map<String, String> mdcContext) {
        try {
            // 构建日志数据
            Map<String, Object> logData = buildLogData(logLevel, loggerName, message, throwable, mdcContext);
            
            // 格式化日志
            String formattedLog = formatter.format(logData);
            
            // 添加颜色（如果启用）
            if (useColor) {
                formattedLog = addColor(formattedLog, logLevel);
            }
            
            // 输出到控制台
            outputLog(formattedLog, logLevel);
            
        } catch (Exception e) {
            logger.error("Failed to write log to console", e);
        }
    }
    
    /**
     * 构建日志数据
     * 
     * @param logLevel 日志级别
     * @param loggerName Logger名称
     * @param message 日志消息
     * @param throwable 异常信息
     * @param mdcContext MDC上下文
     * @return 日志数据映射
     */
    private Map<String, Object> buildLogData(String logLevel, String loggerName, 
                                           String message, Throwable throwable, Map<String, String> mdcContext) {
        Map<String, Object> logData = new java.util.HashMap<>();
        
        logData.put("timestamp", System.currentTimeMillis());
        logData.put("level", logLevel);
        logData.put("logger", loggerName);
        logData.put("message", message);
        logData.put("thread", Thread.currentThread().getName());
        
        if (mdcContext != null && !mdcContext.isEmpty()) {
            logData.put("mdc", mdcContext);
        }
        
        if (throwable != null) {
            logData.put("exception", throwable);
        }
        
        return logData;
    }
    
    /**
     * 添加颜色
     * 
     * @param logContent 日志内容
     * @param logLevel 日志级别
     * @return 带颜色的日志内容
     */
    private String addColor(String logContent, String logLevel) {
        String colorCode = getColorCode(logLevel);
        return colorCode + logContent + RESET;
    }
    
    /**
     * 获取颜色代码
     * 
     * @param logLevel 日志级别
     * @return 颜色代码
     */
    private String getColorCode(String logLevel) {
        switch (logLevel.toUpperCase()) {
            case "ERROR":
                return RED;
            case "WARN":
                return YELLOW;
            case "INFO":
                return GREEN;
            case "DEBUG":
                return BLUE;
            case "TRACE":
                return PURPLE;
            default:
                return CYAN;
        }
    }
    
    /**
     * 输出日志
     * 
     * @param formattedLog 格式化后的日志
     * @param logLevel 日志级别
     */
    private void outputLog(String formattedLog, String logLevel) {
        PrintStream stream = getOutputStream(logLevel);
        stream.println(formattedLog);
        
        // 确保立即输出
        if (stream == System.err) {
            System.err.flush();
        } else {
            System.out.flush();
        }
    }
    
    /**
     * 获取输出流
     * 
     * @param logLevel 日志级别
     * @return 输出流
     */
    private PrintStream getOutputStream(String logLevel) {
        if (useErrorStreamForErrors && ("ERROR".equalsIgnoreCase(logLevel) || "FATAL".equalsIgnoreCase(logLevel))) {
            return System.err;
        }
        return outputStream;
    }
    
    /**
     * 关闭控制台日志写入器
     */
    public void close() {
        // 控制台不需要关闭，但可以做清理工作
        logger.info("ConsoleLogWriter closed");
    }
    
    /**
     * 获取状态信息
     * 
     * @return 状态信息映射
     */
    public Map<String, Object> getStatus() {
        Map<String, Object> status = new java.util.HashMap<>();
        status.put("useColor", useColor);
        status.put("useErrorStreamForErrors", useErrorStreamForErrors);
        status.put("formatterType", formatter.getFormatType());
        return status;
    }
}