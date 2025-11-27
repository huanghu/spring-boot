package org.springframework.boot.starter.enhancedlogging;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * 默认纯文本日志格式化实现
 * <p>
 * 将日志消息格式化为纯文本字符串
 * </p>
 *
 * @author Spring Boot Starter Developer
 * @since 1.0.0
 */
public class DefaultTextLogFormatter implements LogFormatter {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    @Override
    public String format(String level, String message, Map<String, String> mdcFields, Throwable throwable) {
        LocalDateTime now = LocalDateTime.ofInstant(Instant.now(), ZoneId.systemDefault());
        StringBuilder sb = new StringBuilder();

        // 添加时间戳
        sb.append(DATE_TIME_FORMATTER.format(now)).append(" ");

        // 添加日志级别
        sb.append(String.format("%-5s", level)).append(" ");

        // 添加线程名
        sb.append("[")
                .append(Thread.currentThread().getName())
                .append("] ");

        // 添加 MDC 字段
        if (mdcFields != null && !mdcFields.isEmpty()) {
            sb.append("MDC{").append(mdcFields).append("} ");
        }

        // 添加日志消息
        sb.append(message);

        // 添加异常信息
        if (throwable != null) {
            sb.append(" - Exception: ").append(throwable.getMessage());
            // 可以添加堆栈跟踪信息
        }

        return sb.toString();
    }

}
