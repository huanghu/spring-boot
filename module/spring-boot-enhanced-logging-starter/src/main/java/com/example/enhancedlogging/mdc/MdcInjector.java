package com.example.enhancedlogging.mdc;

import org.slf4j.MDC;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.UUID;

/**
 * MDC（Mapped Diagnostic Context）注入器
 * 负责自动注入MDC上下文信息
 * 
 * @author Spring Boot Enhanced Logging Team
 * @version 1.0.0
 */
public class MdcInjector {
    
    private static final String REQUEST_ID_KEY = "requestId";
    private static final String TRACE_ID_KEY = "traceId";
    private static final String SPAN_ID_KEY = "spanId";
    private static final String TIMESTAMP_KEY = "timestamp";
    private static final String THREAD_KEY = "thread";
    
    private final boolean autoInjectRequestId;
    private final boolean autoInjectTraceId;
    private final List<String> customFields;
    
    public MdcInjector(boolean autoInjectRequestId, boolean autoInjectTraceId, List<String> customFields) {
        this.autoInjectRequestId = autoInjectRequestId;
        this.autoInjectTraceId = autoInjectTraceId;
        this.customFields = customFields;
    }
    
    /**
     * 注入基础MDC信息
     * 包括时间戳、线程名等基础信息
     */
    public void injectBasicInfo() {
        // 注入时间戳
        MDC.put(TIMESTAMP_KEY, String.valueOf(System.currentTimeMillis()));
        
        // 注入线程名
        MDC.put(THREAD_KEY, Thread.currentThread().getName());
        
        // 注入请求ID
        if (autoInjectRequestId) {
            injectRequestId();
        }
        
        // 注入追踪ID
        if (autoInjectTraceId) {
            injectTraceId();
        }
    }
    
    /**
     * 注入请求ID
     * 如果已存在则不重复注入
     */
    public void injectRequestId() {
        if (MDC.get(REQUEST_ID_KEY) == null) {
            String requestId = generateRequestId();
            MDC.put(REQUEST_ID_KEY, requestId);
        }
    }
    
    /**
     * 注入追踪ID
     * 如果已存在则不重复注入
     */
    public void injectTraceId() {
        if (MDC.get(TRACE_ID_KEY) == null) {
            String traceId = generateTraceId();
            MDC.put(TRACE_ID_KEY, traceId);
            
            // 同时注入Span ID
            if (MDC.get(SPAN_ID_KEY) == null) {
                String spanId = generateSpanId();
                MDC.put(SPAN_ID_KEY, spanId);
            }
        }
    }
    
    /**
     * 注入自定义字段
     * 
     * @param fieldName 字段名
     * @param fieldValue 字段值
     */
    public void injectCustomField(String fieldName, String fieldValue) {
        if (StringUtils.hasText(fieldName) && fieldValue != null) {
            MDC.put(fieldName, fieldValue);
        }
    }
    
    /**
     * 批量注入自定义字段
     * 
     * @param fields 字段映射
     */
    public void injectCustomFields(java.util.Map<String, String> fields) {
        if (fields != null && !fields.isEmpty()) {
            fields.forEach(this::injectCustomField);
        }
    }
    
    /**
     * 注入配置的自定义字段
     * 这些字段的值需要在外部获取并传入
     */
    public void injectConfiguredCustomFields(java.util.Map<String, String> fieldValues) {
        if (customFields != null && !customFields.isEmpty() && fieldValues != null) {
            for (String field : customFields) {
                String value = fieldValues.get(field);
                if (value != null) {
                    injectCustomField(field, value);
                }
            }
        }
    }
    
    /**
     * 清除MDC信息
     * 清除所有注入的MDC字段
     */
    public void clear() {
        MDC.remove(TIMESTAMP_KEY);
        MDC.remove(THREAD_KEY);
        
        if (autoInjectRequestId) {
            MDC.remove(REQUEST_ID_KEY);
        }
        
        if (autoInjectTraceId) {
            MDC.remove(TRACE_ID_KEY);
            MDC.remove(SPAN_ID_KEY);
        }
        
        // 清除自定义字段
        if (customFields != null && !customFields.isEmpty()) {
            for (String field : customFields) {
                MDC.remove(field);
            }
        }
    }
    
    /**
     * 清除指定的MDC字段
     * 
     * @param key 字段键
     */
    public void clear(String key) {
        if (StringUtils.hasText(key)) {
            MDC.remove(key);
        }
    }
    
    /**
     * 生成请求ID
     * 
     * @return 请求ID
     */
    private String generateRequestId() {
        return "req-" + UUID.randomUUID().toString().replace("-", "");
    }
    
    /**
     * 生成追踪ID
     * 
     * @return 追踪ID
     */
    private String generateTraceId() {
        return "trace-" + UUID.randomUUID().toString().replace("-", "");
    }
    
    /**
     * 生成Span ID
     * 
     * @return Span ID
     */
    private String generateSpanId() {
        return "span-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }
    
    /**
     * 获取当前请求ID
     * 
     * @return 当前请求ID
     */
    public String getCurrentRequestId() {
        return MDC.get(REQUEST_ID_KEY);
    }
    
    /**
     * 获取当前追踪ID
     * 
     * @return 当前追踪ID
     */
    public String getCurrentTraceId() {
        return MDC.get(TRACE_ID_KEY);
    }
    
    /**
     * 获取当前Span ID
     * 
     * @return 当前Span ID
     */
    public String getCurrentSpanId() {
        return MDC.get(SPAN_ID_KEY);
    }
    
    /**
     * 获取所有MDC信息
     * 
     * @return MDC信息映射
     */
    public java.util.Map<String, String> getAllMdcInfo() {
        return MDC.getCopyOfContextMap();
    }
}