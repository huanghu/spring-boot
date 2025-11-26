# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2024-01-01

### Added
- ✨ Initial release of Spring Boot Enhanced Logging Starter
- 📝 Multi-target logging output (console, file, HTTP)
- 🔍 Enhanced MDC auto-injection (requestId, timestamp, thread, traceId, spanId)
- 🛡️ Sensitive field masking with configurable rules
- ⚡ Log sampling and rate limiting support
- 🎨 Configurable log formats (JSON, text, compact)
- 🚀 Spring Boot auto-configuration
- 📚 Comprehensive documentation
- 🧪 Usage examples (Spring Boot and standalone)
- 🔧 Extensible architecture with SPI support

### Features

#### Multi-target Logging Output
- Support for simultaneous output to console, file, and HTTP endpoints
- Each target can be independently enabled/disabled
- Configurable output formats for each target

#### Enhanced MDC Injection
- Automatic injection of requestId, timestamp, thread, traceId, spanId
- Support for custom MDC fields via configuration
- Automatic injection before log output
- Cleanup of MDC context after request completion

#### Sensitive Data Masking
- Configurable sensitive fields (password, idCard, phone, etc.)
- Support for regular expression patterns
- Custom masking strategies via SPI extension
- Built-in masking algorithms (partial replacement, full replacement)

#### Log Sampling & Rate Limiting
- QPS-based rate limiting
- Sampling rate configuration (0.0 to 1.0)
- Per-logger rate limiting support
- Statistics collection for rate limiting

#### Configurable Formats
- JSON format with structured data
- Plain text format for human readability
- Compact mode for reduced log size
- Custom formatters via SPI extension

#### Spring Boot Integration
- Auto-configuration via spring.factories
- Configuration properties with prefix `spring.enhanced.logging`
- ConditionOnProperty for feature enable/disable
- Compatibility with existing Spring Boot logging system

### Configuration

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

### Usage Examples

#### Spring Boot Application
```java
@RestController
public class LoggingExampleController {
    
    @Autowired
    private EnhancedLogger logger;
    
    @GetMapping("/test")
    public String test() {
        logger.info("Test API called");
        return "OK";
    }
}
```

#### Standalone Application
```java
public class StandaloneLoggingExample {
    public static void main(String[] args) {
        EnhancedLogger logger = EnhancedLogger.initialize();
        logger.info("Standalone application started");
    }
}
```

### Known Issues
- No known issues in initial release

### Future Enhancements
- Support for more log formats (XML, CSV)
- Integration with popular log aggregators (ELK, Splunk)
- Advanced filtering capabilities
- Performance optimization for high-throughput systems
- Distributed tracing integration (OpenTelemetry, Jaeger)
- WebSocket log streaming
- Log rotation based on time
- Custom log levels
- Log correlation across microservices

[1.0.0]: https://github.com/spring-projects/spring-boot-enhanced-logging-starter/releases/tag/v1.0.0
