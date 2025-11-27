# Spring Boot Enhanced Logging Starter

一个功能强大的 Spring Boot Starter，为 Spring Boot 项目提供增强型日志子系统。

## 功能特性

### 1. 多目标日志输出
- 支持同时输出到控制台、文件和 HTTP 推送端点
- 每个目标可独立启用或禁用
- 输出格式可配置（JSON、纯文本）

### 2. 增强的 MDC 自动注入
- 自动注入 requestId、timestamp、thread、traceId、spanId
- 可通过配置自定义 MDC 字段
- 自动在日志输出前注入

### 3. 日志脱敏处理
- 可配置脱敏字段（如 password、idCard、phone、email）
- 支持正则匹配
- 支持自定义脱敏策略（SPI 扩展）

### 4. 日志采样与限流
- 支持按 QPS 限制日志打印
- 支持按采样率输出（如 0.1 表示仅输出 10% 的日志）

## 快速开始

### 1. 添加依赖

在你的 Spring Boot 项目中添加以下依赖：

```xml
<dependency>
    <groupId>org.springframework.boot.starter</groupId>
    <artifactId>spring-boot-starter-enhanced-logging</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 2. 配置日志系统

在 `application.yml` 中配置增强型日志系统：

```yaml
spring:
  enhanced-logging:
    enabled: true
    format: JSON
    enabled-targets:
      - CONSOLE
      - FILE
      - HTTP
    file:
      path: logs/enhanced-%d.log
      max-size: 100
      max-history: 30
    http:
      url: http://localhost:8080/api/logs
      timeout: 5000
      batch-size: 100
    mdc:
      enabled: true
      custom-fields:
        app-name: my-application
        environment: production
    sensitive:
      enabled: true
      fields:
        - password
        - idCard
        - phone
        - email
    rate-limiter:
      enabled: true
      qps: 1000
      sample-rate: 0.8
```

### 3. 使用增强型日志

在你的代码中注入 `EnhancedLogger` 并使用：

```java
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.boot.starter.enhancedlogging.EnhancedLogger;

@RestController
public class ExampleController {

    private final EnhancedLogger logger;

    @Autowired
    public ExampleController(EnhancedLogger logger) {
        this.logger = logger;
    }

    @GetMapping("/hello")
    public String hello(String name) {
        logger.info("处理 hello 请求，name: {}", name);
        return "Hello, " + name + "!";
    }
}
```

## 配置说明

### 核心配置

| 配置项 | 描述 | 默认值 |
|--------|------|--------|
| spring.enhanced-logging.enabled | 是否启用增强型日志系统 | true |
| spring.enhanced-logging.format | 日志输出格式（JSON/TEXT） | JSON |
| spring.enhanced-logging.enabled-targets | 启用的日志输出目标 | [CONSOLE] |

### 文件输出配置

| 配置项 | 描述 | 默认值 |
|--------|------|--------|
| spring.enhanced-logging.file.path | 日志文件路径 | logs/enhanced-%d.log |
| spring.enhanced-logging.file.max-size | 日志文件最大大小（MB） | 100 |
| spring.enhanced-logging.file.max-history | 日志文件保留天数 | 30 |

### HTTP 推送配置

| 配置项 | 描述 | 默认值 |
|--------|------|--------|
| spring.enhanced-logging.http.url | HTTP 推送端点 URL | - |
| spring.enhanced-logging.http.timeout | HTTP 推送超时时间（毫秒） | 5000 |
| spring.enhanced-logging.http.batch-size | HTTP 推送批处理大小 | 100 |

### MDC 配置

| 配置项 | 描述 | 默认值 |
|--------|------|--------|
| spring.enhanced-logging.mdc.enabled | 是否启用 MDC 自动注入 | true |
| spring.enhanced-logging.mdc.custom-fields | 自定义 MDC 字段 | - |

### 脱敏配置

| 配置项 | 描述 | 默认值 |
|--------|------|--------|
| spring.enhanced-logging.sensitive.enabled | 是否启用脱敏处理 | true |
| spring.enhanced-logging.sensitive.fields | 脱敏字段列表 | [password, idCard, phone, email] |
| spring.enhanced-logging.sensitive.patterns | 自定义脱敏正则表达式 | - |

### 限流配置

| 配置项 | 描述 | 默认值 |
|--------|------|--------|
| spring.enhanced-logging.rate-limiter.enabled | 是否启用限流 | true |
| spring.enhanced-logging.rate-limiter.qps | QPS 限制 | 1000 |
| spring.enhanced-logging.rate-limiter.sample-rate | 采样率（0.0 - 1.0） | 1.0 |

## 扩展性

### 自定义日志格式化器

实现 `LogFormatter` 接口并在配置类中注册为 Bean：

```java
@Component
public class CustomLogFormatter implements LogFormatter {
    // 实现 format 方法
}
```

### 自定义脱敏策略

实现 `SensitiveFieldMasker` 接口并在配置类中注册为 Bean：

```java
@Component
public class CustomSensitiveFieldMasker implements SensitiveFieldMasker {
    // 实现 maskSensitiveFields 方法
}
```

## 测试

### 单元测试

使用 JUnit 5 和 Mockito 测试各个组件的功能：

- 测试日志格式化器
- 测试脱敏处理器
- 测试 MDC 注入器
- 测试限流功能

### 集成测试

启动 Spring Boot 应用并测试完整的日志流程：

- 测试多目标输出
- 测试 MDC 自动注入
- 测试脱敏处理
- 测试限流效果

## 总结

Spring Boot Enhanced Logging Starter 为 Spring Boot 项目提供了一个功能强大、可扩展的日志系统，支持多目标输出、增强 MDC 注入、日志脱敏和限流等功能。通过自动配置机制，开发者可以轻松集成并使用这些功能，提高日志的可读性、安全性和性能。
