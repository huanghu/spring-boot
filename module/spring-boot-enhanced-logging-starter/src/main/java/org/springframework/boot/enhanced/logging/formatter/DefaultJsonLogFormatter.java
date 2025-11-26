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

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.event.Level;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 默认 JSON 日志格式化实现类
 * 将日志消息格式化为 JSON 格式
 *
 * @author <a href="mailto:huanghu@example.com">Huang Hu</a>
 * @since 1.0.0
 */
public class DefaultJsonLogFormatter implements LogFormatter {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final String TYPE = "json";

    private boolean prettyPrint = false;
    private boolean includeMdc = true;
    private boolean includeStackTrace = true;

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

        this.prettyPrint = Boolean.parseBoolean(options.getOrDefault("prettyPrint", "false"));
        this.includeMdc = Boolean.parseBoolean(options.getOrDefault("includeMdc", "true"));
        this.includeStackTrace = Boolean.parseBoolean(options.getOrDefault("includeStackTrace", "true"));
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
     * @return 格式化后的 JSON 字符串
     */
    private String formatInternal(Level level, String message, Throwable throwable, 
                                 Map<String, String> mdcData, long timestamp, String thread, String logger) {
        Map<String, Object> logMap = new HashMap<>();

        // 基本字段
        logMap.put("timestamp", timestamp);
        logMap.put("level", level.name());
        logMap.put("thread", thread);
        logMap.put("logger", logger);
        logMap.put("message", message);

        // MDC 数据
        if (includeMdc && mdcData != null && !mdcData.isEmpty()) {
            logMap.put("mdc", mdcData);
        }

        // 异常信息
        if (throwable != null) {
            logMap.put("exception", getExceptionInfo(throwable));
        }

        try {
            if (prettyPrint) {
                return OBJECT_MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(logMap);
            } else {
                return OBJECT_MAPPER.writeValueAsString(logMap);
            }
        } catch (JsonProcessingException e) {
            // 如果 JSON 序列化失败，返回简单文本格式
            return formatAsText(level, message, throwable, mdcData, timestamp, thread, logger);
        }
    }

    /**
     * 获取异常信息
     *
     * @param throwable 异常
     * @return 异常信息映射
     */
    private Map<String, Object> getExceptionInfo(Throwable throwable) {
        Map<String, Object> exceptionMap = new HashMap<>();
        exceptionMap.put("className", throwable.getClass().getName());
        exceptionMap.put("message", throwable.getMessage());

        if (includeStackTrace) {
            exceptionMap.put("stackTrace", Arrays.toString(throwable.getStackTrace()));
        }

        if (throwable.getCause() != null) {
            exceptionMap.put("cause", getExceptionInfo(throwable.getCause()));
        }

        return exceptionMap;
    }

    /**
     * 当 JSON 序列化失败时，使用文本格式作为 fallback
     *
     * @param level     日志级别
     * @param message   日志消息
     * @param throwable 异常信息
     * @param mdcData   MDC 数据
     * @param timestamp 时间戳
     * @param thread    线程名
     * @param logger    日志记录器名称
     * @return 文本格式的日志字符串
     */
    private String formatAsText(Level level, String message, Throwable throwable, 
                               Map<String, String> mdcData, long timestamp, String thread, String logger) {
        StringBuilder sb = new StringBuilder();
        sb.append(timestamp).append(" ")
          .append(level.name()).append(" [")
          .append(thread).append("] ")
          .append(logger).append(": ")
          .append(message);

        if (includeMdc && mdcData != null && !mdcData.isEmpty()) {
            sb.append(" MDC:");
            mdcData.forEach((key, value) -> sb.append(" ").append(key).append("=").append(value));
        }

        if (throwable != null) {
            sb.append(" Exception:");
            sb.append(" " + throwable.getClass().getName() + ": " + throwable.getMessage());
            if (includeStackTrace) {
                for (StackTraceElement element : throwable.getStackTrace()) {
                    sb.append("\n    at " + element);
                }
            }
        }

        return sb.toString();
    }

    public boolean isPrettyPrint() {
        return prettyPrint;
    }

    public void setPrettyPrint(boolean prettyPrint) {
        this.prettyPrint = prettyPrint;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DefaultJsonLogFormatter that = (DefaultJsonLogFormatter) o;
        return prettyPrint == that.prettyPrint && 
               includeMdc == that.includeMdc && 
               includeStackTrace == that.includeStackTrace;
    }

    @Override
    public int hashCode() {
        return Objects.hash(prettyPrint, includeMdc, includeStackTrace);
    }

    @Override
    public String toString() {
        return "DefaultJsonLogFormatter{" +
               "prettyPrint=" + prettyPrint +
               ", includeMdc=" + includeMdc +
               ", includeStackTrace=" + includeStackTrace +
               '}';
    }
}
