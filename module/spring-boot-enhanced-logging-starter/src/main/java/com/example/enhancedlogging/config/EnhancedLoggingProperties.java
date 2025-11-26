package com.example.enhancedlogging.config;

import com.example.enhancedlogging.core.LoggingOutputTarget;
import com.example.enhancedlogging.support.DefaultSensitiveFieldMasker;
import com.example.enhancedlogging.support.SensitiveFieldMasker;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Positive;
import javax.validation.constraints.PositiveOrZero;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Enhanced Logging Properties
 * Holds all configuration options for the enhanced logging starter.
 *
 * @author Example
 */
@ConfigurationProperties(prefix = "enhanced.logging")
@Validated
public class EnhancedLoggingProperties {

    /**
     * Whether enhanced logging is enabled.
     */
    private boolean enabled = true;

    /**
     * Log output targets.
     */
    private Output output = new Output();

    /**
     * MDC (Mapped Diagnostic Context) configuration.
     */
    private Mdc mdc = new Mdc();

    /**
     * Sensitive field masking configuration.
     */
    private Sensitive sensitive = new Sensitive();

    /**
     * Log sampling and rate limiting configuration.
     */
    private Sampling sampling = new Sampling();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Output getOutput() {
        return output;
    }

    public void setOutput(Output output) {
        this.output = output;
    }

    public Mdc getMdc() {
        return mdc;
    }

    public void setMdc(Mdc mdc) {
        this.mdc = mdc;
    }

    public Sensitive getSensitive() {
        return sensitive;
    }

    public void setSensitive(Sensitive sensitive) {
        this.sensitive = sensitive;
    }

    public Sampling getSampling() {
        return sampling;
    }

    public void setSampling(Sampling sampling) {
        this.sampling = sampling;
    }

    /**
     * Output configuration for different targets.
     */
    public static class Output {

        /**
         * Enabled output targets.
         */
        private Set<LoggingOutputTarget> enabledTargets = Set.of(LoggingOutputTarget.CONSOLE);

        /**
         * Log format (JSON, TEXT, COMPACT).
         */
        private String format = "TEXT";

        /**
         * Console output configuration.
         */
        private Console console = new Console();

        /**
         * File output configuration.
         */
        private File file = new File();

        /**
         * HTTP output configuration.
         */
        private Http http = new Http();

        public Set<LoggingOutputTarget> getEnabledTargets() {
            return enabledTargets;
        }

        public void setEnabledTargets(Set<LoggingOutputTarget> enabledTargets) {
            this.enabledTargets = enabledTargets;
        }

        public String getFormat() {
            return format;
        }

        public void setFormat(String format) {
            this.format = format;
        }

        public Console getConsole() {
            return console;
        }

        public void setConsole(Console console) {
            this.console = console;
        }

        public File getFile() {
            return file;
        }

        public void setFile(File file) {
            this.file = file;
        }

        public Http getHttp() {
            return http;
        }

        public void setHttp(Http http) {
            this.http = http;
        }

        /**
         * Console output configuration.
         */
        public static class Console {
            private boolean enabled = true;
            private String pattern = "%d{yyyy-MM-dd HH:mm:ss.SSS} %-5level %logger{36} - %msg%n";

            public boolean isEnabled() {
                return enabled;
            }

            public void setEnabled(boolean enabled) {
                this.enabled = enabled;
            }

            public String getPattern() {
                return pattern;
            }

            public void setPattern(String pattern) {
                this.pattern = pattern;
            }
        }

        /**
         * File output configuration.
         */
        public static class File {
            private boolean enabled = false;
            private String path = "logs/application.log";
            private String pattern = "%d{yyyy-MM-dd HH:mm:ss.SSS} %-5level %logger{36} - %msg%n";
            private int maxFileSize = 10;
            private int maxHistory = 7;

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

            public String getPattern() {
                return pattern;
            }

            public void setPattern(String pattern) {
                this.pattern = pattern;
            }

            public int getMaxFileSize() {
                return maxFileSize;
            }

            public void setMaxFileSize(int maxFileSize) {
                this.maxFileSize = maxFileSize;
            }

            public int getMaxHistory() {
                return maxHistory;
            }

            public void setMaxHistory(int maxHistory) {
                this.maxHistory = maxHistory;
            }
        }

        /**
         * HTTP output configuration.
         */
        public static class Http {
            private boolean enabled = false;
            @NotEmpty
            private String url = "http://localhost:8080/logs";
            private String method = "POST";
            private int connectTimeout = 5000;
            private int readTimeout = 5000;
            private Map<String, String> headers = new HashMap<>();

            public boolean isEnabled() {
                return enabled;
            }

            public void setEnabled(boolean enabled) {
                this.enabled = enabled;
            }

            public String getUrl() {
                return url;
            }

            public void setUrl(String url) {
                this.url = url;
            }

            public String getMethod() {
                return method;
            }

            public void setMethod(String method) {
                this.method = method;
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

            public Map<String, String> getHeaders() {
                return headers;
            }

            public void setHeaders(Map<String, String> headers) {
                this.headers = headers;
            }
        }
    }

    /**
     * MDC configuration.
     */
    public static class Mdc {
        private boolean enabled = true;
        private boolean injectRequestId = true;
        private boolean injectTimestamp = true;
        private boolean injectThread = true;
        private boolean injectTraceId = true;
        private boolean injectSpanId = true;
        private Map<String, String> customFields = new HashMap<>();

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public boolean isInjectRequestId() {
            return injectRequestId;
        }

        public void setInjectRequestId(boolean injectRequestId) {
            this.injectRequestId = injectRequestId;
        }

        public boolean isInjectTimestamp() {
            return injectTimestamp;
        }

        public void setInjectTimestamp(boolean injectTimestamp) {
            this.injectTimestamp = injectTimestamp;
        }

        public boolean isInjectThread() {
            return injectThread;
        }

        public void setInjectThread(boolean injectThread) {
            this.injectThread = injectThread;
        }

        public boolean isInjectTraceId() {
            return injectTraceId;
        }

        public void setInjectTraceId(boolean injectTraceId) {
            this.injectTraceId = injectTraceId;
        }

        public boolean isInjectSpanId() {
            return injectSpanId;
        }

        public void setInjectSpanId(boolean injectSpanId) {
            this.injectSpanId = injectSpanId;
        }

        public Map<String, String> getCustomFields() {
            return customFields;
        }

        public void setCustomFields(Map<String, String> customFields) {
            this.customFields = customFields;
        }
    }

    /**
     * Sensitive field masking configuration.
     */
    public static class Sensitive {
        private boolean enabled = true;
        private Class<? extends SensitiveFieldMasker> maskerClass = DefaultSensitiveFieldMasker.class;
        private Map<String, String> fields = new HashMap<>();

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public Class<? extends SensitiveFieldMasker> getMaskerClass() {
            return maskerClass;
        }

        public void setMaskerClass(Class<? extends SensitiveFieldMasker> maskerClass) {
            this.maskerClass = maskerClass;
        }

        public Map<String, String> getFields() {
            return fields;
        }

        public void setFields(Map<String, String> fields) {
            this.fields = fields;
        }
    }

    /**
     * Log sampling and rate limiting configuration.
     */
    public static class Sampling {
        private boolean enabled = false;
        @Min(0)
        @PositiveOrZero
        private double rate = 1.0;
        @Min(1)
        private int maxQps = 1000;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public double getRate() {
            return rate;
        }

        public void setRate(double rate) {
            this.rate = rate;
        }

        public int getMaxQps() {
            return maxQps;
        }

        public void setMaxQps(int maxQps) {
            this.maxQps = maxQps;
        }
    }
}
