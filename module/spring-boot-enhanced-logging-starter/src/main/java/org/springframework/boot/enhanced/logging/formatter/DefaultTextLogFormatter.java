/*
 * Copyright 2023 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.boot.enhanced.logging.formatter;

import org.slf4j.event.Level;
import org.springframework.util.StringUtils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import java.util.Objects;

/**
 * 默认文本日志格式化实现类
 * 将日志消息格式化为纯文本格式
 *
 * @author <a href="mailto:huanghu@example.com">Huang Hu</a>
 * @since 1.0.0
 */
public class DefaultTextLogFormatter implements LogFormatter {

    private static final String TYPE = "text";
    private static final String DEFAULT_DATE_FORMAT = "yyyy-MM-dd HH:mm:ss.SSS";

    private String dateFormat = DEFAULT_DATE_FORMAT;
    private boolean includeMdc = true;
    private boolean includeStackTrace = true;
    private boolean includeLoggerName = true;
    private boolean includeThreadName = true;

    private SimpleDateFormat simpleDateFormat;

    /**
     * 构造函数
     */
    public DefaultTextLogFormatter() {
        this.simpleDateFormat = new SimpleDateFormat(dateFormat);
    }

    @Override
    public String format(Level level, String message, Map<String, String> mdcData, 
                        long timestamp, String thread, String logger) {
        return formatInternal(level, message, null, mdcData, timestamp, thread, logger);
    }

    @Override
    public String format(Level level, String message, Throwable throwable, 
                        Map<String, String> mdcData, long timestamp, String thread, String logger) {
        return formatInternal(level, message, throwable, mdcData, timestamp, thread, logger);
    }

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public void setOptions(Map<String, String> options) {
        if (options == null) {
            return;
        }

        if (options.containsKey("dateFormat")) {
            setDateFormat(options.get("dateFormat"));
        }

        this.includeMdc = Boolean.parseBoolean(options.getOrDefault("includeMdc", "true"));
        this.includeStackTrace = Boolean.parseBoolean(options.getOrDefault("includeStackTrace", "true"));
        this.includeLoggerName = Boolean.parseBoolean(options.getOrDefault("includeLoggerName", "true"));
        this.includeThreadName = Boolean.parseBoolean(options.getOrDefault("includeThreadName", "true"));
    }

    /**
     * 内部格式化方法
     *
     * @param level     日志级别
     * @param message   日志消息
     * @param throwable 异常信息
     * @param mdcData   MDC 数据
     * @param timestamp 时间戳
     * @param thread    线程名
     * @param logger    日志记录器名称
     * @return 格式化后的文本字符串
     */
    private String formatInternal(Level level, String message, Throwable throwable, 
                                 Map<String, String> mdcData, long timestamp, String thread, String logger) {
        StringBuilder sb = new StringBuilder();

        // 时间戳
        sb.append(formatTimestamp(timestamp)).append(" ");

        // 日志级别（固定宽度，右对齐）
        sb.append(String.format("%-5s", level.name())).append(" ");

        // 线程名
        if (includeThreadName) {
            sb.append("[").append(thread).append("] ");
        }

        // 日志记录器名称
        if (includeLoggerName) {
            sb.append(logger).append(": ");
        }

        // 日志消息
        sb.append(message);

        // MDC 数据
        if (includeMdc && mdcData != null && !mdcData.isEmpty()) {
            sb.append(" MDC:");
            mdcData.forEach((key, value) -> {
                sb.append(" ").append(key).append("=").append(value);
            });
        }

        // 异常信息
        if (throwable != null) {
            sb.append(" Exception:");
            appendExceptionInfo(sb, throwable, 0);
        }

        return sb.toString();
    }

    /**
     * 格式化时间戳
     *
     * @param timestamp 时间戳
     * @return 格式化后的时间字符串
     */
    private String formatTimestamp(long timestamp) {
        synchronized (simpleDateFormat) {
            return simpleDateFormat.format(new Date(timestamp));
        }
    }

    /**
     * 追加异常信息到字符串构建器
     *
     * @param sb        字符串构建器
     * @param throwable 异常
     * @param depth     异常深度（用于格式化嵌套异常）
     */
    private void appendExceptionInfo(StringBuilder sb, Throwable throwable, int depth) {
        if (throwable == null) {
            return;
        }

        // 缩进
        for (int i = 0; i <= depth; i++) {
            sb.append(" ");
        }

        // 异常类名和消息
        sb.append(throwable.getClass().getName()).append(": ").append(throwable.getMessage());

        // 堆栈跟踪
        if (includeStackTrace) {
            for (StackTraceElement element : throwable.getStackTrace()) {
                sb.append("\n");
                for (int i = 0; i <= depth + 1; i++) {
                    sb.append(" ");
                }
                sb.append("at " + element);
            }
        }

        // 处理嵌套异常
        if (throwable.getCause() != null) {
            sb.append("\nCaused by:");
            appendExceptionInfo(sb, throwable.getCause(), depth + 1);
        }
    }

    public String getDateFormat() {
        return dateFormat;
    }

    public void setDateFormat(String dateFormat) {
        if (StringUtils.hasText(dateFormat)) {
            this.dateFormat = dateFormat;
            this.simpleDateFormat = new SimpleDateFormat(dateFormat);
        }
    }

    public boolean isIncludeMdc() {
        return includeMdc;
    }

    public void setIncludeMdc(boolean includeMdc) {
        this.includeMdc = includeMdc;
    }

    public boolean isIncludeStackTrace() {
        return includeStackTrace;
    }

    public void setIncludeStackTrace(boolean includeStackTrace) {
        this.includeStackTrace = includeStackTrace;
    }

    public boolean isIncludeLoggerName() {
        return includeLoggerName;
    }

    public void setIncludeLoggerName(boolean includeLoggerName) {
        this.includeLoggerName = includeLoggerName;
    }

    public boolean isIncludeThreadName() {
        return includeThreadName;
    }

    public void setIncludeThreadName(boolean includeThreadName) {
        this.includeThreadName = includeThreadName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DefaultTextLogFormatter that = (DefaultTextLogFormatter) o;
        return includeMdc == that.includeMdc &&
               includeStackTrace == that.includeStackTrace &&
               includeLoggerName == that.includeLoggerName &&
               includeThreadName == that.includeThreadName &&
               Objects.equals(dateFormat, that.dateFormat);
    }

    @Override
    public int hashCode() {
        return Objects.hash(dateFormat, includeMdc, includeStackTrace, includeLoggerName, includeThreadName);
    }

    @Override
    public String toString() {
        return "DefaultTextLogFormatter{" +
               "dateFormat='" + dateFormat + '\'' +
               ", includeMdc=" + includeMdc +
               ", includeStackTrace=" + includeStackTrace +
               ", includeLoggerName=" + includeLoggerName +
               ", includeThreadName=" + includeThreadName +
               '}';
    }
}
