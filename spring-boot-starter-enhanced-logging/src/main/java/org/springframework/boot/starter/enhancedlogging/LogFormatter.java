package org.springframework.boot.starter.enhancedlogging;

import java.util.Map;

/**
 * 日志格式化接口
 * <p>
 * 定义了日志格式化的标准方法，支持不同格式的日志输出
 * </p>
 *
 * @author Spring Boot Starter Developer
 * @since 1.0.0
 */
public interface LogFormatter {

    /**
     * 格式化日志消息
     *
     * @param level     日志级别
     * @param message   日志消息
     * @param mdcFields MDC 字段
     * @param throwable 异常信息
     * @return 格式化后的日志字符串
     */
    String format(String level, String message, Map<String, String> mdcFields, Throwable throwable);

}
