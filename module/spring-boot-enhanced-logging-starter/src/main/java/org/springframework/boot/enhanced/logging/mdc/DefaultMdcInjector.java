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

package org.springframework.boot.enhanced.logging.mdc;

import org.slf4j.MDC;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 默认 MDC 注入器实现类
 * 提供 MDC 数据的自动注入和清理功能
 *
 * @author <a href="mailto:huanghu@example.com">Huang Hu</a>
 * @since 1.0.0
 */
public class DefaultMdcInjector implements MdcInjector {

    private static final String REQUEST_ID_HEADER = "X-Request-Id";
    private static final String TRACE_ID_HEADER = "X-B3-TraceId";
    private static final String SPAN_ID_HEADER = "X-B3-SpanId";

    private static final AtomicLong REQUEST_ID_COUNTER = new AtomicLong(0);

    private Set<String> defaultFields = new HashSet<>();
    private Map<String, String> customFields = new ConcurrentHashMap<>();

    @Override
    public void initialize(Set<String> defaultFields, Map<String, String> customFields) {
        if (defaultFields != null) {
            this.defaultFields = new HashSet<>(defaultFields);
        }
        if (customFields != null) {
            this.customFields.putAll(customFields);
        }
    }

    @Override
    public void injectDefaultFields() {
        for (String fieldName : defaultFields) {
            switch (fieldName.toLowerCase()) {
                case "requestid":
                    injectRequestId();
                    break;
                case "timestamp":
                    injectTimestamp();
                    break;
                case "thread":
                    injectThreadName();
                    break;
                case "traceid":
                    injectTraceId();
                    break;
                case "spanid":
                    injectSpanId();
                    break;
                default:
                    // 未知的默认字段，跳过
                    break;
            }
        }
    }

    @Override
    public void injectCustomFields() {
        for (Map.Entry<String, String> entry : customFields.entrySet()) {
            String fieldName = entry.getKey();
            String fieldValue = entry.getValue();
            injectField(fieldName, fieldValue);
        }
    }

    @Override
    public void injectAllFields() {
        injectDefaultFields();
        injectCustomFields();
    }

    @Override
    public void injectField(String fieldName, String fieldValue) {
        if (StringUtils.hasText(fieldName) && fieldValue != null) {
            MDC.put(fieldName, fieldValue);
        }
    }

    @Override
    public void injectFields(Map<String, String> fields) {
        if (fields == null || fields.isEmpty()) {
            return;
        }

        for (Map.Entry<String, String> entry : fields.entrySet()) {
            injectField(entry.getKey(), entry.getValue());
        }
    }

    @Override
    public void clearField(String fieldName) {
        if (StringUtils.hasText(fieldName)) {
            MDC.remove(fieldName);
        }
    }

    @Override
    public void clearAllFields() {
        MDC.clear();
    }

    @Override
    public Map<String, String> getCurrentMdc() {
        return MDC.getCopyOfContextMap();
    }

    @Override
    public void addCustomField(String fieldName, String fieldValue) {
        if (StringUtils.hasText(fieldName) && fieldValue != null) {
            customFields.put(fieldName, fieldValue);
        }
    }

    @Override
    public void removeCustomField(String fieldName) {
        if (StringUtils.hasText(fieldName)) {
            customFields.remove(fieldName);
        }
    }

    @Override
    public Map<String, String> getCustomFields() {
        return new HashMap<>(customFields);
    }

    /**
     * 注入请求 ID
     */
    private void injectRequestId() {
        String requestId = getRequestIdFromHeader();
        if (requestId == null) {
            requestId = generateRequestId();
        }
        MDC.put("requestId", requestId);
    }

    /**
     * 从请求头中获取请求 ID
     *
     * @return 请求 ID，如果不存在则返回 null
     */
    private String getRequestIdFromHeader() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                return request.getHeader(REQUEST_ID_HEADER);
            }
        } catch (Exception e) {
            // 如果不是 Web 环境，返回 null
        }
        return null;
    }

    /**
     * 生成请求 ID
     *
     * @return 生成的请求 ID
     */
    private String generateRequestId() {
        long counter = REQUEST_ID_COUNTER.incrementAndGet();
        String uuid = UUID.randomUUID().toString().replace("-", "");
        return uuid.substring(0, 8) + counter;
    }

    /**
     * 注入时间戳
     */
    private void injectTimestamp() {
        MDC.put("timestamp", String.valueOf(System.currentTimeMillis()));
    }

    /**
     * 注入线程名
     */
    private void injectThreadName() {
        MDC.put("thread", Thread.currentThread().getName());
    }

    /**
     * 注入 Trace ID
     */
    private void injectTraceId() {
        String traceId = getTraceIdFromHeader();
        if (traceId == null) {
            traceId = generateTraceId();
        }
        MDC.put("traceId", traceId);
    }

    /**
     * 从请求头中获取 Trace ID
     *
     * @return Trace ID，如果不存在则返回 null
     */
    private String getTraceIdFromHeader() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                return request.getHeader(TRACE_ID_HEADER);
            }
        } catch (Exception e) {
            // 如果不是 Web 环境，返回 null
        }
        return null;
    }

    /**
     * 生成 Trace ID
     *
     * @return 生成的 Trace ID
     */
    private String generateTraceId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 注入 Span ID
     */
    private void injectSpanId() {
        String spanId = getSpanIdFromHeader();
        if (spanId == null) {
            spanId = generateSpanId();
        }
        MDC.put("spanId", spanId);
    }

    /**
     * 从请求头中获取 Span ID
     *
     * @return Span ID，如果不存在则返回 null
     */
    private String getSpanIdFromHeader() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                return request.getHeader(SPAN_ID_HEADER);
            }
        } catch (Exception e) {
            // 如果不是 Web 环境，返回 null
        }
        return null;
    }

    /**
     * 生成 Span ID
     *
     * @return 生成的 Span ID
     */
    private String generateSpanId() {
        UUID uuid = UUID.randomUUID();
        return Long.toHexString(uuid.getLeastSignificantBits());
    }

    @Override
    public String toString() {
        return "DefaultMdcInjector{" +
               "defaultFields=" + defaultFields +
               ", customFields=" + customFields +
               '}';
    }
}
