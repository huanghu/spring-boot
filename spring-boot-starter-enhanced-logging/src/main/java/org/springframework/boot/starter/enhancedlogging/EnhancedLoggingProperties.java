package org.springframework.boot.starter.enhancedlogging;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 增强型日志配置属性类
 * <p>
 * 用于接收 application.yml 中的增强型日志配置参数
 * </p>
 *
 * @author Spring Boot Starter Developer
 * @since 1.0.0
 */
@ConfigurationProperties(prefix = "spring.enhanced-logging")
public class EnhancedLoggingProperties {

    /**
     * 是否启用增强型日志系统
     */
    private boolean enabled = true;

    /**
     * 日志输出格式：JSON、TEXT、COMPACT
     */
    private String format = "TEXT";

    /**
     * 启用的日志输出目标
     */
    private List<LoggingOutputTarget> enabledTargets = new ArrayList<>();

    /**
     * 文件输出配置
     */
    @NestedConfigurationProperty
    private FileOutputProperties file = new FileOutputProperties();

    /**
     * HTTP 输出配置
     */
    @NestedConfigurationProperty
    private HttpOutputProperties http = new HttpOutputProperties();

    /**
     * MDC 配置
     */
    @NestedConfigurationProperty
    private MdcProperties mdc = new MdcProperties();

    /**
     * 脱敏配置
     */
    @NestedConfigurationProperty
    private SensitiveProperties sensitive = new SensitiveProperties();

    /**
     * 限流配置
     */
    @NestedConfigurationProperty
    private RateLimiterProperties rateLimiter = new RateLimiterProperties();

    // Getters and Setters

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }

    public List<LoggingOutputTarget> getEnabledTargets() {
        return enabledTargets;
    }

    public void setEnabledTargets(List<LoggingOutputTarget> enabledTargets) {
        this.enabledTargets = enabledTargets;
    }

    public FileOutputProperties getFile() {
        return file;
    }

    public void setFile(FileOutputProperties file) {
        this.file = file;
    }

    public HttpOutputProperties getHttp() {
        return http;
    }

    public void setHttp(HttpOutputProperties http) {
        this.http = http;
    }

    public MdcProperties getMdc() {
        return mdc;
    }

    public void setMdc(MdcProperties mdc) {
        this.mdc = mdc;
    }

    public SensitiveProperties getSensitive() {
        return sensitive;
    }

    public void setSensitive(SensitiveProperties sensitive) {
        this.sensitive = sensitive;
    }

    public RateLimiterProperties getRateLimiter() {
        return rateLimiter;
    }

    public void setRateLimiter(RateLimiterProperties rateLimiter) {
        this.rateLimiter = rateLimiter;
    }

    /**
     * 文件输出配置内部类
     */
    public static class FileOutputProperties {
        /**
         * 日志文件路径
         */
        private String path = "logs/enhanced.log";

        /**
         * 日志文件最大大小（MB）
         */
        private int maxSize = 100;

        /**
         * 日志文件保留天数
         */
        private int maxHistory = 30;

        // Getters and Setters

        public String getPath() {
            return path;
        }

        public void setPath(String path) {
            this.path = path;
        }

        public int getMaxSize() {
            return maxSize;
        }

        public void setMaxSize(int maxSize) {
            this.maxSize = maxSize;
        }

        public int getMaxHistory() {
            return maxHistory;
        }

        public void setMaxHistory(int maxHistory) {
            this.maxHistory = maxHistory;
        }
    }

    /**
     * HTTP 输出配置内部类
     */
    public static class HttpOutputProperties {
        /**
         * HTTP 推送端点 URL
         */
        private String url;

        /**
         * HTTP 推送超时时间（毫秒）
         */
        private int timeout = 5000;

        /**
         * HTTP 推送批处理大小
         */
        private int batchSize = 100;

        // Getters and Setters

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public int getTimeout() {
            return timeout;
        }

        public void setTimeout(int timeout) {
            this.timeout = timeout;
        }

        public int getBatchSize() {
            return batchSize;
        }

        public void setBatchSize(int batchSize) {
            this.batchSize = batchSize;
        }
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
         * 自定义 MDC 字段
         */
        private Map<String, String> customFields = new HashMap<>();

        // Getters and Setters

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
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
    public static class SensitiveProperties {
        /**
         * 是否启用脱敏
         */
        private boolean enabled = true;

        /**
         * 脱敏字段列表
         */
        private List<String> fields = new ArrayList<>();

        /**
         * 脱敏正则表达式映射
         */
        private Map<String, String> patterns = new HashMap<>();

        // Getters and Setters

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public List<String> getFields() {
            return fields;
        }

        public void setFields(List<String> fields) {
            this.fields = fields;
        }

        public Map<String, String> getPatterns() {
            return patterns;
        }

        public void setPatterns(Map<String, String> patterns) {
            this.patterns = patterns;
        }
    }

    /**
     * 限流配置内部类
     */
    public static class RateLimiterProperties {
        /**
         * 是否启用限流
         */
        private boolean enabled = false;

        /**
         * QPS 限制
         */
        private double qps = 1000.0;

        /**
         * 采样率（0.0 - 1.0）
         */
        private double sampleRate = 1.0;

        // Getters and Setters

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

        public double getSampleRate() {
            return sampleRate;
        }

        public void setSampleRate(double sampleRate) {
            this.sampleRate = sampleRate;
        }
    }
}
