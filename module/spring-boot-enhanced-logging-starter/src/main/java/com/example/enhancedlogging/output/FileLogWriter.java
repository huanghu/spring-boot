package com.example.enhancedlogging.output;

import com.example.enhancedlogging.formatter.LogFormatter;
import com.example.enhancedlogging.formatter.DefaultTextLogFormatter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.Map;

/**
 * 文件日志写入器
 * 负责将日志写入到文件
 * 
 * @author Spring Boot Enhanced Logging Team
 * @version 1.0.0
 */
public class FileLogWriter {
    
    private static final Logger logger = LoggerFactory.getLogger(FileLogWriter.class);
    private static final DateTimeFormatter FILE_NAME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    private final String basePath;
    private final String filePrefix;
    private final boolean dailyRolling;
    private final LogFormatter formatter;
    
    private final Map<String, BufferedWriter> fileWriters;
    private final Lock writerLock;
    private String currentDate;
    
    /**
     * 构造函数
     * 
     * @param basePath 基础路径
     * @param filePrefix 文件前缀
     * @param dailyRolling 是否按日滚动
     * @param formatter 日志格式化器
     */
    public FileLogWriter(String basePath, String filePrefix, boolean dailyRolling, LogFormatter formatter) {
        this.basePath = basePath;
        this.filePrefix = filePrefix;
        this.dailyRolling = dailyRolling;
        this.formatter = formatter != null ? formatter : new DefaultTextLogFormatter();
        
        this.fileWriters = new ConcurrentHashMap<>();
        this.writerLock = new ReentrantLock();
        this.currentDate = LocalDateTime.now().format(FILE_NAME_FORMATTER);
        
        // 确保目录存在
        ensureDirectoryExists();
        
        logger.info("FileLogWriter initialized - basePath: {}, filePrefix: {}, dailyRolling: {}",
                basePath, filePrefix, dailyRolling);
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
            // 检查是否需要滚动文件
            if (dailyRolling) {
                checkAndRollFile();
            }
            
            // 格式化日志
            Map<String, Object> logData = buildLogData(logLevel, loggerName, message, throwable, mdcContext);
            String formattedLog = formatter.format(logData);
            
            // 写入文件
            writeToFile(formattedLog);
            
        } catch (Exception e) {
            logger.error("Failed to write log to file", e);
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
     * 写入文件
     * 
     * @param logContent 日志内容
     * @throws IOException IO异常
     */
    private void writeToFile(String logContent) throws IOException {
        writerLock.lock();
        try {
            String fileName = getCurrentFileName();
            BufferedWriter writer = getFileWriter(fileName);
            
            writer.write(logContent);
            writer.newLine();
            writer.flush();
            
        } finally {
            writerLock.unlock();
        }
    }
    
    /**
     * 获取文件写入器
     * 
     * @param fileName 文件名
     * @return 文件写入器
     * @throws IOException IO异常
     */
    private BufferedWriter getFileWriter(String fileName) throws IOException {
        return fileWriters.computeIfAbsent(fileName, k -> {
            try {
                Path filePath = Paths.get(basePath, fileName);
                return new BufferedWriter(new FileWriter(filePath.toFile(), true));
            } catch (IOException e) {
                logger.error("Failed to create file writer for: {}", fileName, e);
                throw new RuntimeException("Failed to create file writer", e);
            }
        });
    }
    
    /**
     * 获取当前文件名
     * 
     * @return 文件名
     */
    private String getCurrentFileName() {
        String dateStr = dailyRolling ? LocalDateTime.now().format(FILE_NAME_FORMATTER) : currentDate;
        return filePrefix + "-" + dateStr + ".log";
    }
    
    /**
     * 检查并滚动文件
     * 
     * @throws IOException IO异常
     */
    private void checkAndRollFile() throws IOException {
        String newDate = LocalDateTime.now().format(FILE_NAME_FORMATTER);
        if (!newDate.equals(currentDate)) {
            writerLock.lock();
            try {
                if (!newDate.equals(currentDate)) {
                    // 关闭旧的写入器
                    closeCurrentWriters();
                    currentDate = newDate;
                }
            } finally {
                writerLock.unlock();
            }
        }
    }
    
    /**
     * 关闭当前写入器
     */
    private void closeCurrentWriters() {
        for (BufferedWriter writer : fileWriters.values()) {
            try {
                writer.close();
            } catch (IOException e) {
                logger.warn("Failed to close file writer", e);
            }
        }
        fileWriters.clear();
    }
    
    /**
     * 确保目录存在
     */
    private void ensureDirectoryExists() {
        try {
            Path path = Paths.get(basePath);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }
        } catch (IOException e) {
            logger.error("Failed to create directory: {}", basePath, e);
            throw new RuntimeException("Failed to create directory", e);
        }
    }
    
    /**
     * 关闭文件写入器
     */
    public void close() {
        writerLock.lock();
        try {
            closeCurrentWriters();
            logger.info("FileLogWriter closed");
        } finally {
            writerLock.unlock();
        }
    }
}