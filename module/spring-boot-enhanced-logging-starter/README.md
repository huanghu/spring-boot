# Spring Boot Enhanced Logging Starter

一个功能强大的Spring Boot增强型日志子系统，为Spring Boot项目提供全方位的日志增强能力。

## 功能特性

### 1. 多目标日志输出
- 支持同时输出到控制台、文件、HTTP端点
- 每个输出目标可独立启用/禁用
- 输出格式可配置（JSON、纯文本、紧凑模式）

### 2. 增强的MDC自动注入
- 自动注入requestId、timestamp、thread、traceId、spanId
- 支持通过配置自定义MDC字段
- 自动在日志输出前注入

### 3. 智能日志脱敏
- 可配置脱敏字段（如password、idCard、phone等）
- 支持正则表达式匹配
- 支持自定义脱敏策略
- 提供SPI扩展点

### 4. 日志采样与限流
- 支持按QPS限制日志打印
- 支持按采样率输出（如0.1表示仅输出10%的日志）
- 基于令牌桶算法实现

## 设计架构

### 组件结构图
```
┌─────────────────────────────────────────────────────────┐
│                     EnhancedLogger                      │
│  (核心入口类，统一日志记录接口)                          │
└─────────────────────────────────────────────────────────┘
                               │
                               ▼
┌─────────────────────────────────────────────────────────┐
│                     LogProcessor                        │
│  (日志处理流程：MDC注入 → 脱敏 → 限流 → 格式化 → 输出)   │
└─────────────────────────────────────────────────────────┘
                               │
               ┌──────────────┴──────────────┐
               ▼                             ▼
┌─────────────────┐                ┌──────────────────┐
│   MdcInjector   │                │ LoggingRateLimiter│
│  (MDC自动注入)  │                │  (日志限流)       │
└─────────────────┘                └──────────────────┘
               │                             │
               ▼                             ▼
┌─────────────────────┐          ┌─────────────────────┐
│ SensitiveFieldMasker│          │   LogFormatter      │
│   (敏感字段脱敏)    │          │   (日志格式化)      │
└─────────────────────┘          └─────────────────────┘
                               │
               ┌──────────────┴──────────────┐
               ▼                             ▼
┌─────────────────┐                ┌──────────────────┐
│  ConsoleLogWriter│               │   FileLogWriter   │
│  (控制台输出)    │               │   (文件输出)      │
└─────────────────┘                └──────────────────┘
               │                             │
               ▼                             ▼
┌─────────────────┐                ┌──────────────────┐
│   HttpLogSender │                │   CustomOutputter │
│  (HTTP推送)     │                │   (自定义输出)    │
└─────────────────┘                └──────────────────┘
```

### 关键类职责

1. **EnhancedLogger** - 核心入口类，提供统一的日志记录接口
2. **EnhancedLoggingProperties** - 配置类，集中管理所有日志配置
3. **EnhancedLoggingAutoConfiguration** - 自动配置类，基于Spring Boot自动装配机制
4. **LogFormatter** - 日志格式化接口，支持JSON和文本格式
5. **MdcInjector** - MDC注入器，自动注入上下文信息
6. **SensitiveFieldMasker** - 脱敏处理器，保护敏感数据
7. **LoggingRateLimiter** - 日志限流器，控制日志输出速率
8. **LogOutputter** - 日志输出器接口，支持多目标输出

## 自动配置触发机制

该Starter基于Spring Boot的自动配置机制，通过以下方式触发：

1. **spring.factories** - 在`META-INF/spring.factories`中注册自动配置类
2. **@ConditionalOnClass** - 当类路径中存在`EnhancedLogger`时触发
3. **@ConditionalOnProperty** - 当配置`spring.enhanced.logging.enabled=true`时触发（默认开启）
4. **@EnableConfigurationProperties** - 启用配置属性绑定

## 快速开始

### 1. 添加依赖

在你的Spring Boot项目中添加以下依赖：

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-enhanced-logging-starter</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 2. 配置日志

在`application.yml`中配置增强型日志：

```yaml
spring:
  enhanced:
    logging:
      enabled: true
      output-format: json
      pretty-print: true
      output-targets: console, file
      file-path: logs/enhanced.log
      
      mdc:
        enabled: true
        include-request-id: true
        include-trace-id: true
        custom-fields:
          - application: my-app
          - environment: production
      
      masker:
        enabled: true
        default-fields: password, idCard, phone
        custom-rules:
          email:
            pattern: '[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}'
            replacement: '***@***'
      
      rate:
        enabled: false
        qps: 100
        sampling-rate: 0.1
```

### 3. 使用增强型日志

```java
import org.springframework.boot.enhanced.logging.EnhancedLogger;

@RestController
public class MyController {
    
    // 获取增强型日志实例
    private final EnhancedLogger logger = EnhancedLogger.getLogger(MyController.class);
    
    @GetMapping("/test")
    public String test() {
        // 记录日志
        logger.info("Processing request with sensitive data: {}", 
            "{\"username\":\"test\", \"password\":\"secret123\"}");
        
        return "success";
    }
}
```

## 配置说明

### 核心配置

| 配置项 | 类型 | 默认值 | 说明 |
|--------|------|--------|------|
| spring.enhanced.logging.enabled | boolean | true | 是否启用增强型日志 |
| spring.enhanced.logging.output-format | string | text | 输出格式：json 或 text |
| spring.enhanced.logging.pretty-print | boolean | false | 是否美化JSON输出 |
| spring.enhanced.logging.date-format | string | yyyy-MM-dd HH:mm:ss.SSS | 日期格式 |
| spring.enhanced.logging.output-targets | list | console | 输出目标：console, file, http |

### 文件输出配置

| 配置项 | 类型 | 默认值 | 说明 |
|--------|------|--------|------|
| spring.enhanced.logging.file-path | string | logs/enhanced.log | 日志文件路径 |

### HTTP输出配置

| 配置项 | 类型 | 默认值 | 说明 |
|--------|------|--------|------|
| spring.enhanced.logging.http-endpoint | string | - | HTTP端点地址 |
| spring.enhanced.logging.http-connect-timeout | int | 5000 | 连接超时（毫秒） |
| spring.enhanced.logging.http-read-timeout | int | 10000 | 读取超时（毫秒） |
| spring.enhanced.logging.http-authorization | string | - | 授权头信息 |

### MDC配置

| 配置项 | 类型 | 默认值 | 说明 |
|--------|------|--------|------|
| spring.enhanced.logging.mdc.enabled | boolean | true | 是否启用MDC |
| spring.enhanced.logging.mdc.include-request-id | boolean | true | 是否包含requestId |
| spring.enhanced.logging.mdc.include-timestamp | boolean | true | 是否包含timestamp |
| spring.enhanced.logging.mdc.include-thread | boolean | true | 是否包含thread |
| spring.enhanced.logging.mdc.include-trace-id | boolean | true | 是否包含traceId |
| spring.enhanced.logging.mdc.include-span-id | boolean | true | 是否包含spanId |
| spring.enhanced.logging.mdc.custom-fields | map | - | 自定义MDC字段 |

### 脱敏配置

| 配置项 | 类型 | 默认值 | 说明 |
|--------|------|--------|------|
| spring.enhanced.logging.masker.enabled | boolean | true | 是否启用脱敏 |
| spring.enhanced.logging.masker.default-fields | list | password, idCard, phone | 默认脱敏字段 |
| spring.enhanced.logging.masker.custom-rules | map | - | 自定义脱敏规则 |

### 限流配置

| 配置项 | 类型 | 默认值 | 说明 |
|--------|------|--------|------|
| spring.enhanced.logging.rate.enabled | boolean | false | 是否启用限流 |
| spring.enhanced.logging.rate.qps | int | - | 每秒最大日志数量 |
| spring.enhanced.logging.rate.sampling-rate | double | - | 采样率（0-1） |

## 扩展能力

### 1. 自定义日志格式

实现`LogFormatter`接口：

```java
public class CustomLogFormatter implements LogFormatter {
    @Override
    public String format(Level level, String loggerName, String message) {
        // 自定义格式化逻辑
        return String.format("[%s] %s - %s", level, loggerName, message);
    }
    
    // 其他方法...
}
```

### 2. 自定义脱敏策略

实现`SensitiveFieldMasker`接口：

```java
public class CustomSensitiveFieldMasker implements SensitiveFieldMasker {
    @Override
    public String mask(String message) {
        // 自定义脱敏逻辑
        return message.replaceAll("\\d{11}", "***-****-****");
    }
    
    // 其他方法...
}
```

### 3. 自定义日志输出器

实现`LogOutputter`接口：

```java
public class KafkaLogOutputter implements LogOutputter {
    @Override
    public void output(Level level, String message, String formattedMessage) {
        // 发送到Kafka
        kafkaTemplate.send("logs-topic", formattedMessage);
    }
    
    // 其他方法...
}
```

### 4. 自定义MDC注入器

实现`MdcInjector`接口：

```java
public class CustomMdcInjector implements MdcInjector {
    @Override
    public void injectDefaultFields() {
        // 自定义MDC字段注入
        MDC.put("customField", "customValue");
    }
    
    // 其他方法...
}
```

## 测试建议

### 单元测试

1. **组件测试** - 对每个核心组件进行单元测试
2. **集成测试** - 测试组件之间的协作
3. **性能测试** - 测试限流和性能表现
4. **边界测试** - 测试极端条件下的行为

### 集成测试

1. **Spring Boot集成测试** - 使用`@SpringBootTest`测试自动配置
2. **多环境测试** - 测试不同配置组合下的行为
3. **并发测试** - 测试多线程环境下的稳定性
4. **异常测试** - 测试异常场景下的日志处理

## 性能考虑

1. **异步处理** - HTTP输出采用异步批量发送
2. **缓冲机制** - 文件输出使用缓冲减少IO操作
3. **高效算法** - 脱敏和限流采用高效算法
4. **资源管理** - 合理的资源池配置

## 兼容性

- Spring Boot 2.5+ 和 3.0+
- Java 8+ 和 Java 17+
- SLF4J 1.7+ 和 2.0+
- 支持Logback、Log4j2等主流日志框架

## 故障排除

### 常见问题

1. **日志不输出** - 检查配置是否正确，确保`enabled=true`
2. **脱敏不生效** - 检查脱敏规则是否正确，确保`masker.enabled=true`
3. **MDC字段缺失** - 检查MDC配置，确保对应字段开启
4. **限流不生效** - 检查限流配置，确保`rate.enabled=true`

### 调试技巧

1. **启用DEBUG日志** - 设置`logging.level.org.springframework.boot.enhanced.logging=DEBUG`
2. **查看状态端点** - 访问`/log-status`查看日志系统状态
3. **检查输出器状态** - 确保输出器可用
4. **查看统计信息** - 查看限流和输出统计

## 版本历史

### 1.0.0 (2023-10-01)
- 初始版本
- 支持多目标日志输出
- 增强的MDC自动注入
- 智能日志脱敏
- 日志采样与限流
- Spring Boot自动配置

## 贡献指南

1. Fork 项目
2. 创建功能分支
3. 提交更改
4. 编写测试
5. 提交Pull Request

## 许可证

Apache License 2.0

## 联系方式

如有问题或建议，请通过以下方式联系：

- GitHub Issues: [项目地址]
- Email: huanghu@example.com
