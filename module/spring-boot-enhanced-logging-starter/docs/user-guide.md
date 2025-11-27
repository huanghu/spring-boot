# Spring Boot Enhanced Logging Starter - User Guide

## Table of Contents

1. [Introduction](#introduction)
2. [Features](#features)
3. [Quick Start](#quick-start)
4. [Configuration](#configuration)
5. [Usage Examples](#usage-examples)
6. [Advanced Topics](#advanced-topics)
7. [Troubleshooting](#troubleshooting)
8. [FAQ](#faq)

## Introduction

Spring Boot Enhanced Logging Starter is a powerful logging framework that extends the capabilities of the standard Spring Boot logging system. It provides advanced features such as multi-target output, enhanced MDC support, sensitive data masking, and rate limiting.

## Features

### 1. Multi-target Logging Output
- Support for simultaneous output to console, file, and HTTP endpoints
- Each target can be independently enabled/disabled
- Configurable output formats for each target

### 2. Enhanced MDC Injection
- Automatic injection of requestId, timestamp, thread, traceId, spanId
- Support for custom MDC fields via configuration
- Automatic injection before log output
- Cleanup of MDC context after request completion

### 3. Sensitive Data Masking
- Configurable sensitive fields (password, idCard, phone, etc.)
- Support for regular expression patterns
- Custom masking strategies via SPI extension
- Built-in masking algorithms (partial replacement, full replacement)

### 4. Log Sampling & Rate Limiting
- QPS-based rate limiting
- Sampling rate configuration (0.0 to 1.0)
- Per-logger rate limiting support
- Statistics collection for rate limiting

### 5. Configurable Formats
- JSON format with structured data
- Plain text format for human readability
- Compact mode for reduced log size
- Custom formatters via SPI extension

## Quick Start

### 1. Add Dependency

Add the following dependency to your Spring Boot project's pom.xml:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-enhanced-logging-starter</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 2. Enable Enhanced Logging

Add the following configuration to your application.yml:

```yaml
spring:
  enhanced:
    logging:
      enabled: true
```

### 3. Use EnhancedLogger

Inject and use the EnhancedLogger in your code:

```java
import org.springframework.boot.enhanced.logging.EnhancedLogger;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LoggingExampleController {
    
    private final EnhancedLogger logger;
    
    public LoggingExampleController(EnhancedLogger logger) {
        this.logger = logger;
    }
    
    @GetMapping("/test")
    public String test() {
        logger.info("Test API called");
        return "OK";
    }
}
```

## Configuration

### Full Configuration Example

```yaml
spring:
  enhanced:
    logging:
      enabled: true
      format: json
      output-targets:
        - console
        - file
        - http
      file:
        path: logs/enhanced.log
        max-size: 10MB
        max-history: 30
      http:
        url: http://localhost:8080/logs
        batch-size: 10
        batch-interval: 5000
      mdc:
        enabled: true
        custom-fields:
          - user_id
          - tenant_id
      sensitive:
        enabled: true
        fields:
          - password
          - idCard
          - phone
      rate-limiting:
        enabled: true
        qps: 100
        sampling-rate: 0.1
```

### Configuration Properties

#### Core Properties

| Property | Type | Default | Description |
|----------|------|---------|-------------|
| spring.enhanced.logging.enabled | boolean | false | Whether to enable enhanced logging |
| spring.enhanced.logging.format | string | text | Log format (json, text, compact) |
| spring.enhanced.logging.output-targets | list | [console] | Output targets (console, file, http) |

#### File Output Properties

| Property | Type | Default | Description |
|----------|------|---------|-------------|
| spring.enhanced.logging.file.path | string | logs/enhanced.log | Log file path |
| spring.enhanced.logging.file.max-size | string | 10MB | Maximum log file size |
| spring.enhanced.logging.file.max-history | integer | 30 | Maximum number of log files to keep |

#### HTTP Output Properties

| Property | Type | Default | Description |
|----------|------|---------|-------------|
| spring.enhanced.logging.http.url | string | - | HTTP endpoint URL |
| spring.enhanced.logging.http.batch-size | integer | 10 | Batch size for HTTP requests |
| spring.enhanced.logging.http.batch-interval | integer | 5000 | Batch interval in milliseconds |

#### MDC Properties

| Property | Type | Default | Description |
|----------|------|---------|-------------|
| spring.enhanced.logging.mdc.enabled | boolean | true | Whether to enable MDC injection |
| spring.enhanced.logging.mdc.custom-fields | list | - | Custom MDC fields to inject |

#### Sensitive Data Masking Properties

| Property | Type | Default | Description |
|----------|------|---------|-------------|
| spring.enhanced.logging.sensitive.enabled | boolean | true | Whether to enable sensitive data masking |
| spring.enhanced.logging.sensitive.fields | list | [password, idCard, phone] | Sensitive fields to mask |

#### Rate Limiting Properties

| Property | Type | Default | Description |
|----------|------|---------|-------------|
| spring.enhanced.logging.rate-limiting.enabled | boolean | false | Whether to enable rate limiting |
| spring.enhanced.logging.rate-limiting.qps | integer | 100 | Maximum QPS |
| spring.enhanced.logging.rate-limiting.sampling-rate | double | 1.0 | Sampling rate (0.0 to 1.0) |

## Usage Examples

### Basic Logging

```java
logger.info("This is an info message");
logger.warn("This is a warning message");
logger.error("This is an error message");
```

### Logging with Parameters

```java
logger.info("User {} logged in from IP {}", "john.doe", "192.168.1.100");
```

### Logging with Exceptions

```java
try {
    // Some code that might throw an exception
} catch (Exception e) {
    logger.error("An error occurred while processing request", e);
}
```

### Custom MDC Fields

```java
logger.putMdcField("user_id", "12345");
logger.putMdcField("tenant_id", "abc123");
logger.info("User action performed");
```

### Sensitive Data Masking

```java
Map<String, Object> data = new HashMap<>();
data.put("username", "john.doe");
data.put("password", "secret123"); // This will be masked
logger.info("User credentials: {}", data);
```

## Advanced Topics

### Custom Formatters

You can create custom log formatters by implementing the `LogFormatter` interface:

```java
public class CustomLogFormatter implements LogFormatter {
    
    @Override
    public String format(LogLevel level, String message, Throwable throwable, Map<String, String> mdcData) {
        // Custom formatting logic
        return formattedLog;
    }
}
```

Then register it via SPI by creating a file `META-INF/services/org.springframework.boot.enhanced.logging.format.LogFormatter`:

```
com.example.CustomLogFormatter
```

### Custom Masking Strategies

You can create custom masking strategies by implementing the `SensitiveFieldMasker` interface:

```java
public class CustomSensitiveFieldMasker implements SensitiveFieldMasker {
    
    @Override
    public String mask(String fieldName, String fieldValue) {
        // Custom masking logic
        return maskedValue;
    }
}
```

Then register it via SPI by creating a file `META-INF/services/org.springframework.boot.enhanced.logging.mask.SensitiveFieldMasker`:

```
com.example.CustomSensitiveFieldMasker
```

### Custom Output Targets

You can create custom output targets by implementing the `LogOutputter` interface:

```java
public class CustomLogOutputter implements LogOutputter {
    
    @Override
    public void initialize(OutputterConfig config) {
        // Initialization logic
    }
    
    @Override
    public void output(String formattedLog) {
        // Output logic
    }
}
```

Then register it via SPI by creating a file `META-INF/services/org.springframework.boot.enhanced.logging.output.LogOutputter`:

```
com.example.CustomLogOutputter
```

## Troubleshooting

### Common Issues

1. **EnhancedLogger is not being injected**
   - Make sure you have added the dependency to your pom.xml
   - Make sure you have enabled enhanced logging in your configuration
   - Check if Spring Boot is scanning the package where EnhancedLogger is located

2. **Logs are not being output**
   - Check if the output targets are correctly configured
   - Check if the log level is set appropriately
   - Check if rate limiting is enabled and the QPS is too low

3. **Sensitive data is not being masked**
   - Check if sensitive data masking is enabled
   - Check if the field names are correctly configured
   - Check if the data is being passed as a Map or Object

4. **MDC fields are not being injected**
   - Check if MDC is enabled
   - Check if the custom fields are correctly configured
   - Check if you are using the EnhancedLogger for logging

### Debugging

You can enable debug logging for the enhanced logging system by adding the following to your application.yml:

```yaml
logging:
  level:
    org.springframework.boot.enhanced.logging: DEBUG
```

## FAQ

### Q: Can I use this starter with existing Spring Boot logging configuration?

A: Yes, the enhanced logging starter is designed to work alongside the existing Spring Boot logging system. You can continue to use your existing logback-spring.xml or log4j2.xml configuration.

### Q: Does this starter support Logback and Log4j2?

A: Yes, the enhanced logging starter is compatible with both Logback and Log4j2. It uses SLF4J as the logging facade, so it works with any SLF4J-compatible logging framework.

### Q: Can I use this starter in a non-Spring Boot application?

A: Yes, you can use the enhanced logging starter in a non-Spring Boot application by manually initializing the EnhancedLogger:

```java
EnhancedLogger logger = EnhancedLogger.initialize();
```

### Q: How does rate limiting work?

A: The rate limiting feature uses a token bucket algorithm to limit the number of log messages that are output per second. You can configure the maximum QPS and sampling rate.

### Q: How does sensitive data masking work?

A: The sensitive data masking feature scans the log message for sensitive fields and replaces their values with masked values. It supports both exact field matching and regular expression matching.

## Support

If you have any questions or issues, please create an issue on GitHub or contact the project team.
