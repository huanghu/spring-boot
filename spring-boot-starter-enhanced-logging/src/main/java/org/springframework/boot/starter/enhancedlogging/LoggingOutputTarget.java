package org.springframework.boot.starter.enhancedlogging;

/**
 * 日志输出目标枚举
 * <p>
 * 定义了日志可以输出的不同目标类型
 * </p>
 *
 * @author Spring Boot Starter Developer
 * @since 1.0.0
 */
public enum LoggingOutputTarget {

    /**
     * 控制台输出
     */
    CONSOLE,

    /**
     * 文件输出
     */
    FILE,

    /**
     * HTTP 推送输出
     */
    HTTP

}
