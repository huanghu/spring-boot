package com.example.enhancedlogging.masker;

/**
 * 敏感字段脱敏处理器接口
 * 定义敏感信息脱敏的标准接口
 * 
 * @author Spring Boot Enhanced Logging Team
 * @version 1.0.0
 */
public interface SensitiveFieldMasker {
    
    /**
     * 对文本进行脱敏处理
     * 
     * @param text 原始文本
     * @return 脱敏后的文本
     */
    String mask(String text);
    
    /**
     * 对指定字段进行脱敏处理
     * 
     * @param fieldName 字段名称
     * @param fieldValue 字段值
     * @return 脱敏后的字段值
     */
    String maskField(String fieldName, String fieldValue);
    
    /**
     * 是否支持对指定字段进行脱敏
     * 
     * @param fieldName 字段名称
     * @return 是否支持脱敏
     */
    boolean supports(String fieldName);
    
    /**
     * 获取脱敏处理器名称
     * 
     * @return 处理器名称
     */
    String getName();
}