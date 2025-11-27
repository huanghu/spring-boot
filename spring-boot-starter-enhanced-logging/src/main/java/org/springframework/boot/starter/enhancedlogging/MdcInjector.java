package org.springframework.boot.starter.enhancedlogging;

import org.slf4j.MDC;
import org.springframework.boot.starter.enhancedlogging.EnhancedLoggingProperties.MdcProperties;

import java.util.Map;
import java.util.UUID;

/**
 * MDC 注入器
 * <p>
 * 自动注入 requestId、timestamp、thread、traceId、spanId 等上下文信息到 MDC
 * </p>
 *
 * @author Spring Boot Starter Developer
 * @since 1.0.0
 */
public class MdcInjector {

    private final MdcProperties mdcProperties;

    public MdcInjector(MdcProperties mdcProperties) {
        this.mdcProperties = mdcProperties;
    }

    /**
     * 注入默认 MDC 字段
     */
    public void injectDefaultFields() {
        if (!mdcProperties.isEnabled()) {
            return;
        }

        // 注入 requestId
        MDC.put("requestId", generateRequestId());

        // 注入 timestamp
        MDC.put("timestamp", String.valueOf(System.currentTimeMillis()));

        // 注入 thread 名称
        MDC.put("thread", Thread.currentThread().getName());

        // 注入 traceId 和 spanId（模拟分布式链路跟踪）
        MDC.put("traceId", generateTraceId());
        MDC.put("spanId", generateSpanId());

        // 注入自定义 MDC 字段
        injectCustomFields();
    }

    /**
     * 注入自定义 MDC 字段
     */
    private void injectCustomFields() {
        Map<String, String> customFields = mdcProperties.getCustomFields();
        if (customFields != null && !customFields.isEmpty()) {
            for (Map.Entry<String, String> entry : customFields.entrySet()) {
                MDC.put(entry.getKey(), entry.getValue());
            }
        }
    }

    /**
     * 清除 MDC 字段
     */
    public void clear() {
        if (mdcProperties.isEnabled()) {
            MDC.clear();
        }
    }

    /**
     * 生成 requestId
     *
     * @return requestId
     */
    private String generateRequestId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }

    /**
     * 生成 traceId
     *
     * @return traceId
     */
    private String generateTraceId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 生成 spanId
     *
     * @return spanId
     */
    private String generateSpanId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }

}
