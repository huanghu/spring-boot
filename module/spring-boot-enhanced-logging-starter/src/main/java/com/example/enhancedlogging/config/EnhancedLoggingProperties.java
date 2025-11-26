package com.example.enhancedlogging.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import java.util.ArrayList;
import java.util.List;

/**
 * 增强日志配置属性类
 * 用于配置增强日志系统的各项参数
 * 
 * @author Spring Boot Enhanced Logging Team
 * @version 1.0.0
 */
@ConfigurationProperties(prefix = "enhanced.logging")
public class EnhancedLoggingProperties {
    
    /**
     * 是否启用增强日志系统
     */
    private boolean enabled = true;
    
    /**
     * 控制台输出配置
     */
    private ConsoleConfig console = new ConsoleConfig();
    
    /**
     * 文件输出配置
     */
    private FileConfig file = new FileConfig();
    
    /**
     * HTTP推送配置
     */
    private HttpConfig http = new HttpConfig();
    
    /**
     * MDC配置
     */
    private MdcConfig mdc = new MdcConfig();
    
    /**
     * 脱敏配置
     */
    private SensitiveConfig sensitive = new SensitiveConfig();
    
    /**
     * 限流配置
     */
    private RateLimitConfig rateLimit = new RateLimitConfig();
    
    /**
     * 日志格式配置
     */
    private FormatConfig format = new FormatConfig();
    
    /**
     * 控制台输出配置类
     */
    public static class ConsoleConfig {
        private boolean enabled = true;
        private String format = "text";
        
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
    }
    
    /**
     * 文件输出配置类
     */
    public static class FileConfig {
        private boolean enabled = false;
        private String path = "logs/enhanced.log";
        private String format = "json";
        private long maxSize = 100 * 1024 * 1024; // 100MB
        private int maxFiles = 10;
        
        public boolean isEnabled() {
            return enabled;
        }
        
        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
        
        public String getPath() {
            return path;
        }
        
        public void setPath(String path) {
            this.path = path;
        }
        
        public String getFormat() {
            return format;
        }
        
        public void setFormat(String format) {
            this.format = format;
        }
        
        public long getMaxSize() {
            return maxSize;
        }
        
        public void setMaxSize(long maxSize) {
            this.maxSize = maxSize;
        }
        
        public int getMaxFiles() {
            return maxFiles;
        }
        
        public void setMaxFiles(int maxFiles) {
            this.maxFiles = maxFiles;
        }
    }
    
    /**
     * HTTP推送配置类
     */
    public static class HttpConfig {
        private boolean enabled = false;
        private String endpoint;
        private int connectTimeout = 5000;
        private int readTimeout = 5000;
        private String format = "json";
        
        public boolean isEnabled() {
            return enabled;
        }
        
        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
        
        public String getEndpoint() {
            return endpoint;
        }
        
        public void setEndpoint(String endpoint) {
            this.endpoint = endpoint;
        }
        
        public int getConnectTimeout() {
            return connectTimeout;
        }
        
        public void setConnectTimeout(int connectTimeout) {
            this.connectTimeout = connectTimeout;
        }
        
        public int getReadTimeout() {
            return readTimeout;
        }
        
        public void setReadTimeout(int readTimeout) {
            this.readTimeout = readTimeout;
        }
        
        public String getFormat() {
            return format;
        }
        
        public void setFormat(String format) {
            this.format = format;
        }
    }
    
    /**
     * MDC配置类
     */
    public static class MdcConfig {
        private boolean enabled = true;
        private List<String> customFields = new ArrayList<>();
        private boolean autoInjectRequestId = true;
        private boolean autoInjectTraceId = true;
        
        public boolean isEnabled() {
            return enabled;
        }
        
        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
        
        public List<String> getCustomFields() {
            return customFields;
        }
        
        public void setCustomFields(List<String> customFields) {
            this.customFields = customFields;
        }
        
        public boolean isAutoInjectRequestId() {
            return autoInjectRequestId;
        }
        
        public void setAutoInjectRequestId(boolean autoInjectRequestId) {
            this.autoInjectRequestId = autoInjectRequestId;
        }
        
        public boolean isAutoInjectTraceId() {
            return autoInjectTraceId;
        }
        
        public void setAutoInjectTraceId(boolean autoInjectTraceId) {
            this.autoInjectTraceId = autoInjectTraceId;
        }
    }
    
    /**
     * 脱敏配置类
     */
    public static class SensitiveConfig {
        private boolean enabled = true;
        private List<String> sensitiveFields = new ArrayList<>();
        private String maskPattern = "***";
        
        public SensitiveConfig() {
            // 默认脱敏字段
            sensitiveFields.add("password");
            sensitiveFields.add("idCard");
            sensitiveFields.add("phone");
            sensitiveFields.add("email");
            sensitiveFields.add("bankCard");
        }
        
        public boolean isEnabled() {
            return enabled;
        }
        
        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
        
        public List<String> getSensitiveFields() {
            return sensitiveFields;
        }
        
        public void setSensitiveFields(List<String> sensitiveFields) {
            this.sensitiveFields = sensitiveFields;
        }
        
        public String getMaskPattern() {
            return maskPattern;
        }
        
        public void setMaskPattern(String maskPattern) {
            this.maskPattern = maskPattern;
        }
    }
    
    /**
     * 限流配置类
     */
    public static class RateLimitConfig {
        private boolean enabled = false;
        private double samplingRate = 1.0;
        private int maxQps = 1000;
        
        public boolean isEnabled() {
            return enabled;
        }
        
        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
        
        public double getSamplingRate() {
            return samplingRate;
        }
        
        public void setSamplingRate(double samplingRate) {
            this.samplingRate = samplingRate;
        }
        
        public int getMaxQps() {
            return maxQps;
        }
        
        public void setMaxQps(int maxQps) {
            this.maxQps = maxQps;
        }
    }
    
    /**
     * 格式配置类
     */
    public static class FormatConfig {
        private String defaultFormat = "text";
        private boolean includeTimestamp = true;
        private boolean includeThreadName = true;
        private boolean includeLogLevel = true;
        private boolean includeLoggerName = true;
        
        public String getDefaultFormat() {
            return defaultFormat;
        }
        
        public void setDefaultFormat(String defaultFormat) {
            this.defaultFormat = defaultFormat;
        }
        
        public boolean isIncludeTimestamp() {
            return includeTimestamp;
        }
        
        public void setIncludeTimestamp(boolean includeTimestamp) {
            this.includeTimestamp = includeTimestamp;
        }
        
        public boolean isIncludeThreadName() {
            return includeThreadName;
        }
        
        public void setIncludeThreadName(boolean includeThreadName) {
            this.includeThreadName = includeThreadName;
        }
        
        public boolean isIncludeLogLevel() {
            return includeLogLevel;
        }
        
        public void setIncludeLogLevel(boolean includeLogLevel) {
            this.includeLogLevel = includeLogLevel;
        }
        
        public boolean isIncludeLoggerName() {
            return includeLoggerName;
        }
        
        public void setIncludeLoggerName(boolean includeLoggerName) {
            this.includeLoggerName = includeLoggerName;
        }
    }
    
    // Getters and Setters
    public boolean isEnabled() {
        return enabled;
    }
    
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
    
    public ConsoleConfig getConsole() {
        return console;
    }
    
    public void setConsole(ConsoleConfig console) {
        this.console = console;
    }
    
    public FileConfig getFile() {
        return file;
    }
    
    public void setFile(FileConfig file) {
        this.file = file;
    }
    
    public HttpConfig getHttp() {
        return http;
    }
    
    public void setHttp(HttpConfig http) {
        this.http = http;
    }
    
    public MdcConfig getMdc() {
        return mdc;
    }
    
    public void setMdc(MdcConfig mdc) {
        this.mdc = mdc;
    }
    
    public SensitiveConfig getSensitive() {
        return sensitive;
    }
    
    public void setSensitive(SensitiveConfig sensitive) {
        this.sensitive = sensitive;
    }
    
    public RateLimitConfig getRateLimit() {
        return rateLimit;
    }
    
    public void setRateLimit(RateLimitConfig rateLimit) {
        this.rateLimit = rateLimit;
    }
    
    public FormatConfig getFormat() {
        return format;
    }
    
    public void setFormat(FormatConfig format) {
        this.format = format;
    }
}