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

package org.springframework.boot.enhanced.logging;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;
import org.springframework.boot.enhanced.logging.output.LoggingOutputTarget;
import org.springframework.util.StringUtils;

import java.util.*;

/**
 * 增强型日志配置属性类
 * 提供对增强型日志系统的所有配置选项
 *
 * @author <a href="mailto:huanghu@example.com">Huang Hu</a>
 * @since 1.0.0
 */
@ConfigurationProperties(prefix = "spring.boot.enhanced.logging")
public class EnhancedLoggingProperties {

    /**
     * 是否启用增强型日志系统
     */
    private boolean enabled = true;

    /**
     * 日志输出格式
     */
    private Format format = Format.JSON;

    /**
     * 启用的日志输出目标
     */
    private Set<LoggingOutputTarget> enabledTargets = new HashSet<>(Arrays.asList(
            LoggingOutputTarget.CONSOLE, LoggingOutputTarget.FILE
    ));

    /**
     * 日志文件路径
     */
    private String filePath = "logs/enhanced.log";

    /**
     * HTTP 推送端点 URL
     */
    private String httpEndpoint;

    /**
     * MDC 配置
     */
    @NestedConfigurationProperty
    private MdcProperties mdc = new MdcProperties();

    /**
     * 脱敏配置
     */
    @NestedConfigurationProperty
    private MaskingProperties masking = new MaskingProperties();

    /**
     * 限流配置
     */
    @NestedConfigurationProperty
    private RateLimitingProperties rateLimiting = new RateLimitingProperties();

    /**
     * 日志格式枚举
     */
    public enum Format {
        /**
         * JSON 格式
         */
        JSON,
        /**
         * 纯文本格式
         */
        TEXT,
        /**
         * 紧凑格式
         */
        COMPACT
    }

    /**
     * MDC 配置内部类
     */
    public static class MdcProperties {

        /**
         * 是否启用 MDC 自动注入
         */
        private boolean enabled = true;

        /**
         * 自动注入的默认字段
         */
        private Set<String> defaultFields = new HashSet<>(Arrays.asList(
                "requestId", "timestamp", "thread", "traceId", "spanId"
        ));

        /**
         * 自定义 MDC 字段
         */
        private Map<String, String> customFields = new HashMap<>();

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public Set<String> getDefaultFields() {
            return defaultFields;
        }

        public void setDefaultFields(Set<String> defaultFields) {
            this.defaultFields = defaultFields;
        }

        public Map<String, String> getCustomFields() {
            return customFields;
        }

        public void setCustomFields(Map<String, String> customFields) {
            this.customFields = customFields;
        }
    }

    /**
     * 脱敏配置内部类
     */
    public static class MaskingProperties {

        /**
         * 是否启用脱敏
         */
        private boolean enabled = true;

        /**
         * 脱敏字段配置
         */
        private Map<String, String> fields = new HashMap<>();

        /**
         * 脱敏策略类名
         */
        private String strategyClass;

        public MaskingProperties() {
            // 默认脱敏字段
            fields.put("password", "***");
            fields.put("idCard", "(\\d{6})\\d{8}(\\d{4})" + "$1********$2");
            fields.put("phone", "(\\d{3})\\d{4}(\\d{4})" + "$1****$2");
        }

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public Map<String, String> getFields() {
            return fields;
        }

        public void setFields(Map<String, String> fields) {
            this.fields = fields;
        }

        public String getStrategyClass() {
            return strategyClass;
        }

        public void setStrategyClass(String strategyClass) {
            this.strategyClass = strategyClass;
        }
    }

    /**
     * 限流配置内部类
     */
    public static class RateLimitingProperties {

        /**
         * 是否启用限流
         */
        private boolean enabled = false;

        /**
         * 每秒查询率限制
         */
        private double qps = 1000.0;

        /**
         * 采样率 (0.0 - 1.0)
         */
        private double samplingRate = 1.0;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public double getQps() {
            return qps;
        }

        public void setQps(double qps) {
            this.qps = qps;
        }

        public double getSamplingRate() {
            return samplingRate;
        }

        public void setSamplingRate(double samplingRate) {
            this.samplingRate = samplingRate;
        }
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Format getFormat() {
        return format;
    }

    public void setFormat(Format format) {
        this.format = format;
    }

    public Set<LoggingOutputTarget> getEnabledTargets() {
        return enabledTargets;
    }

    public void setEnabledTargets(Set<LoggingOutputTarget> enabledTargets) {
        this.enabledTargets = enabledTargets;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getHttpEndpoint() {
        return httpEndpoint;
    }

    public void setHttpEndpoint(String httpEndpoint) {
        this.httpEndpoint = httpEndpoint;
    }

    public MdcProperties getMdc() {
        return mdc;
    }

    public void setMdc(MdcProperties mdc) {
        this.mdc = mdc;
    }

    public MaskingProperties getMasking() {
        return masking;
    }

    public void setMasking(MaskingProperties masking) {
        this.masking = masking;
    }

    public RateLimitingProperties getRateLimiting() {
        return rateLimiting;
    }

    public void setRateLimiting(RateLimitingProperties rateLimiting) {
        this.rateLimiting = rateLimiting;
    }

    /**
     * 检查 HTTP 输出目标是否可用
     *
     * @return HTTP 输出目标是否可用
     */
    public boolean isHttpTargetAvailable() {
        return enabledTargets.contains(LoggingOutputTarget.HTTP) && StringUtils.hasText(httpEndpoint);
    }
}
