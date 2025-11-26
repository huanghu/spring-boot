package com.example.enhancedlogging.output;

/**
 * 日志输出目标枚举
 * 定义日志可以输出的不同目标位置
 * 
 * @author Spring Boot Enhanced Logging Team
 * @version 1.0.0
 */
public enum LoggingOutputTarget {
    
    /**
     * 控制台输出
     */
    CONSOLE("console", "控制台输出"),
    
    /**
     * 文件输出
     */
    FILE("file", "文件输出"),
    
    /**
     * HTTP推送输出
     */
    HTTP("http", "HTTP推送输出"),
    
    /**
     * 所有输出目标
     */
    ALL("all", "所有输出目标");
    
    private final String code;
    private final String description;
    
    LoggingOutputTarget(String code, String description) {
        this.code = code;
        this.description = description;
    }
    
    /**
     * 获取编码
     * @return 编码字符串
     */
    public String getCode() {
        return code;
    }
    
    /**
     * 获取描述
     * @return 描述字符串
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * 根据编码获取枚举值
     * @param code 编码字符串
     * @return 对应的枚举值，如果不存在返回null
     */
    public static LoggingOutputTarget fromCode(String code) {
        if (code == null) {
            return null;
        }
        
        for (LoggingOutputTarget target : values()) {
            if (target.code.equalsIgnoreCase(code)) {
                return target;
            }
        }
        return null;
    }
    
    /**
     * 判断是否为有效的输出目标编码
     * @param code 编码字符串
     * @return 是否有效
     */
    public static boolean isValidCode(String code) {
        return fromCode(code) != null;
    }
    
    @Override
    public String toString() {
        return "LoggingOutputTarget{" +
                "code='" + code + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}