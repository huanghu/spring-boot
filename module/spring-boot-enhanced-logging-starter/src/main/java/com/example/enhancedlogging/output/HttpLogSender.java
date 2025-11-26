package com.example.enhancedlogging.output;

import com.example.enhancedlogging.formatter.LogFormatter;
import com.example.enhancedlogging.formatter.DefaultJsonLogFormatter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.RestClientException;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.Map;
import java.util.HashMap;

/**
 * HTTP日志发送器
 * 负责将日志通过HTTP推送到远程端点
 * 
 * @author Spring Boot Enhanced Logging Team
 * @version 1.0.0
 */
public class HttpLogSender {
    
    private static final Logger logger = LoggerFactory.getLogger(HttpLogSender.class);
    
    private final String endpointUrl;
    private final String apiKey;
    private final int timeout;
    private final int retryCount;
    private final boolean async;
    private final LogFormatter formatter;
    
    private final RestTemplate restTemplate;
    private final ExecutorService executorService;
    private final AtomicBoolean running;
    
    /**
     * 构造函数
     * 
     * @param endpointUrl HTTP端点URL
     * @param apiKey API密钥（可选）
     * @param timeout 超时时间（毫秒）
     * @param retryCount 重试次数
     * @param async 是否异步发送
     * @param formatter 日志格式化器
     */
    public HttpLogSender(String endpointUrl, String apiKey, int timeout, 
                        int retryCount, boolean async, LogFormatter formatter) {
        this.endpointUrl = endpointUrl;
        this.apiKey = apiKey;
        this.timeout = timeout;
        this.retryCount = retryCount;
        this.async = async;
        this.formatter = formatter != null ? formatter : new DefaultJsonLogFormatter();
        
        this.restTemplate = new RestTemplate();
        this.executorService = async ? Executors.newSingleThreadExecutor() : null;
        this.running = new AtomicBoolean(true);
        
        logger.info("HttpLogSender initialized - endpoint: {}, async: {}, timeout: {}, retryCount: {}",
                endpointUrl, async, timeout, retryCount);
    }
    
    /**
     * 发送日志
     * 
     * @param logLevel 日志级别
     * @param loggerName Logger名称
     * @param message 日志消息
     * @param throwable 异常信息
     * @param mdcContext MDC上下文
     */
    public void sendLog(String logLevel, String loggerName, String message, 
                       Throwable throwable, Map<String, String> mdcContext) {
        if (!running.get()) {
            logger.warn("HttpLogSender is not running, log will be dropped");
            return;
        }
        
        try {
            // 构建日志数据
            Map<String, Object> logData = buildLogData(logLevel, loggerName, message, throwable, mdcContext);
            
            // 格式化日志
            String formattedLog = formatter.format(logData);
            
            if (async) {
                // 异步发送
                executorService.submit(() -> sendHttpRequest(formattedLog));
            } else {
                // 同步发送
                sendHttpRequest(formattedLog);
            }
        } catch (Exception e) {
            logger.error("Failed to send log via HTTP", e);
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
        Map<String, Object> logData = new HashMap<>();
        
        // 基础信息
        logData.put("timestamp", System.currentTimeMillis());
        logData.put("level", logLevel);
        logData.put("logger", loggerName);
        logData.put("message", message);
        logData.put("thread", Thread.currentThread().getName());
        
        // MDC上下文
        if (mdcContext != null && !mdcContext.isEmpty()) {
            logData.put("mdc", mdcContext);
        }
        
        // 异常信息
        if (throwable != null) {
            Map<String, Object> exceptionData = new HashMap<>();
            exceptionData.put("class", throwable.getClass().getName());
            exceptionData.put("message", throwable.getMessage());
            exceptionData.put("stackTrace", getStackTraceString(throwable));
            logData.put("exception", exceptionData);
        }
        
        // 元数据
        logData.put("hostname", getHostname());
        logData.put("application", getApplicationName());
        
        return logData;
    }
    
    /**
     * 发送HTTP请求
     * 
     * @param logData 日志数据
     */
    private void sendHttpRequest(String logData) {
        int attempt = 0;
        Exception lastException = null;
        
        while (attempt < retryCount && running.get()) {
            try {
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                
                if (apiKey != null && !apiKey.isEmpty()) {
                    headers.set("X-API-Key", apiKey);
                }
                
                HttpEntity<String> request = new HttpEntity<>(logData, headers);
                
                // 这里简化处理，实际使用时可以配置更复杂的RestTemplate
                ResponseEntity<String> response = restTemplate.postForEntity(endpointUrl, request, String.class);
                
                if (response.getStatusCode().is2xxSuccessful()) {
                    logger.debug("Log sent successfully via HTTP - status: {}", response.getStatusCode());
                    return;
                } else {
                    logger.warn("Failed to send log via HTTP - status: {}, body: {}", 
                              response.getStatusCode(), response.getBody());
                }
            } catch (RestClientException e) {
                lastException = e;
                logger.warn("HTTP request failed (attempt {}): {}", attempt + 1, e.getMessage());
            } catch (Exception e) {
                lastException = e;
                logger.warn("Unexpected error during HTTP request (attempt {}): {}", attempt + 1, e.getMessage());
            }
            
            attempt++;
            
            // 重试延迟
            if (attempt < retryCount && running.get()) {
                try {
                    Thread.sleep(100 * attempt); // 递增延迟
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        
        if (lastException != null) {
            logger.error("Failed to send log via HTTP after {} attempts", retryCount, lastException);
        }
    }
    
    /**
     * 获取堆栈跟踪字符串
     * 
     * @param throwable 异常
     * @return 堆栈跟踪字符串
     */
    private String getStackTraceString(Throwable throwable) {
        StringBuilder sb = new StringBuilder();
        sb.append(throwable.toString()).append("\n");
        
        for (StackTraceElement element : throwable.getStackTrace()) {
            sb.append("\tat ").append(element).append("\n");
        }
        
        return sb.toString();
    }
    
    /**
     * 获取主机名
     * 
     * @return 主机名
     */
    private String getHostname() {
        try {
            return java.net.InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return "unknown";
        }
    }
    
    /**
     * 获取应用名称
     * 
     * @return 应用名称
     */
    private String getApplicationName() {
        return System.getProperty("spring.application.name", "unknown");
    }
    
    /**
     * 关闭HTTP日志发送器
     */
    public void shutdown() {
        if (running.compareAndSet(true, false)) {
            logger.info("Shutting down HttpLogSender");
            
            if (executorService != null) {
                executorService.shutdown();
                try {
                    if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                        executorService.shutdownNow();
                    }
                } catch (InterruptedException e) {
                    executorService.shutdownNow();
                    Thread.currentThread().interrupt();
                }
            }
            
            logger.info("HttpLogSender shutdown completed");
        }
    }
    
    /**
     * 获取状态信息
     * 
     * @return 状态信息映射
     */
    public Map<String, Object> getStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("endpointUrl", endpointUrl);
        status.put("async", async);
        status.put("timeout", timeout);
        status.put("retryCount", retryCount);
        status.put("running", running.get());
        return status;
    }
}