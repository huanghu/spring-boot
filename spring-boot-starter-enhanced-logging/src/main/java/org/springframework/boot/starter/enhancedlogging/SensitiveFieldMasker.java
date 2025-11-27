package org.springframework.boot.starter.enhancedlogging;

/**
 * 敏感字段脱敏处理器接口
 * <p>
 * 定义了敏感字段脱敏的标准方法，支持自定义脱敏策略
 * </p>
 *
 * @author Spring Boot Starter Developer
 * @since 1.0.0
 */
public interface SensitiveFieldMasker {

    /**
     * 对敏感字段进行脱敏处理
     *
     * @param message 原始日志消息
     * @return 脱敏后的日志消息
     */
    String maskSensitiveFields(String message);

}
