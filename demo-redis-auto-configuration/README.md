# 🚀 Spring Boot Redis自动配置示例

亲爱的大人！这是一个完整的Spring Boot自动配置示例项目，演示了如何使用条件注解来创建智能的自动配置。

## 📋 项目结构

```
demo-redis-auto-configuration/
├── src/main/java/com/example/redis/
│   ├── properties/           # 配置属性类
│   │   └── RedisConnectionProperties.java
│   ├── client/               # 第三方服务客户端
│   │   └── DemoRedisClient.java
│   ├── autoconfigure/        # 自动配置类
│   │   └── DemoRedisAutoConfiguration.java
│   └── demo/                 # 示例应用
│       └── DemoRedisApplication.java
├── src/main/resources/
│   ├── META-INF/
│   │   └── spring.factories  # 自动配置注册文件
│   ├── application.properties  # 配置文件示例
│   └── application.yml       # YAML配置文件示例
└── pom.xml                   # Maven配置文件
```

## 🎯 功能特点

### 1. 条件注解的使用
- **`@ConditionalOnClass`** - 当类路径下存在指定类时才启用配置
- **`@ConditionalOnProperty`** - 当配置文件中存在指定属性时才启用配置  
- **`@ConditionalOnMissingBean`** - 当容器中不存在指定Bean时才创建
- **`@EnableConfigurationProperties`** - 启用配置属性绑定

### 2. 配置属性绑定
- 使用`@ConfigurationProperties`将配置项绑定到Java对象
- 支持`application.properties`和`application.yml`格式
- 提供默认值和类型安全的配置访问

### 3. 自动配置逻辑
- 智能判断是否需要创建Redis客户端
- 支持连接池配置（可选）
- 自动连接和断开管理

## 🔧 使用方法

### 1. 基本配置

在`application.properties`中添加：

```properties
# 启用Redis自动配置（默认启用）
demo.redis.enabled=true

# Redis连接信息
demo.redis.host=localhost
demo.redis.port=6379
demo.redis.password=
demo.redis.database=0

# 连接池配置
demo.redis.max-connections=10

# 启用连接池（可选）
demo.redis.pool.enabled=false
```

### 2. 使用YAML配置

在`application.yml`中添加：

```yaml
demo:
  redis:
    enabled: true
    host: localhost
    port: 6379
    password: ""
    database: 0
    max-connections: 10
    pool:
      enabled: false
```

### 3. 注入Redis客户端

```java
@Service
public class MyService {
    
    @Autowired(required = false)
    private DemoRedisClient redisClient;
    
    public void doSomething() {
        if (redisClient != null && redisClient.isConnected()) {
            String result = redisClient.executeCommand("SET key value");
            System.out.println("Redis操作结果: " + result);
        }
    }
}
```

## 🧪 运行示例

### 1. 编译项目
```bash
mvn clean compile
```

### 2. 运行应用
```bash
mvn spring-boot:run
```

### 3. 查看输出
应用启动后会显示：
- 自动配置加载信息
- Redis连接状态
- 示例操作执行结果
- Spring容器中的Bean信息

## 🎨 条件注解详解

### @ConditionalOnClass
```java
@ConditionalOnClass(DemoRedisClient.class)
```
只有当`DemoRedisClient`类存在于类路径中时才启用自动配置。

### @ConditionalOnProperty
```java
@ConditionalOnProperty(
    prefix = "demo.redis",
    name = "enabled", 
    havingValue = "true",
    matchIfMissing = true
)
```
- 检查配置文件中`demo.redis.enabled`的值
- `havingValue = "true"` 要求值为true
- `matchIfMissing = true` 如果未配置则默认为true

### @ConditionalOnMissingBean
```java
@ConditionalOnMissingBean(DemoRedisClient.class)
```
只有当Spring容器中不存在`DemoRedisClient`类型的Bean时才创建新的Bean。

### @EnableConfigurationProperties
```java
@EnableConfigurationProperties(RedisConnectionProperties.class)
```
启用配置属性绑定，将配置文件中的属性自动绑定到`RedisConnectionProperties`对象。

## 🔍 调试技巧

### 1. 查看自动配置报告
在`application.properties`中添加：
```properties
debug=true
```
启动时会显示详细的自动配置报告。

### 2. 条件注解日志
设置日志级别为DEBUG：
```properties
logging.level.org.springframework.boot.autoconfigure=DEBUG
```

### 3. 自定义条件
可以创建自定义的条件类：
```java
public class MyCustomCondition implements Condition {
    @Override
    public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
        // 自定义判断逻辑
        return true;
    }
}
```

然后使用：
```java
@Conditional(MyCustomCondition.class)
```

## 🎁 扩展功能

### 1. 多环境配置
支持不同环境的配置：
```yaml
---
spring:
  config:
    activate:
      on-profile: dev
      
demo:
  redis:
    host: dev-redis-server
```

### 2. 属性验证
可以添加JSR-303验证注解：
```java
@ConfigurationProperties("demo.redis")
public class RedisConnectionProperties {
    @NotNull
    @Size(min = 1, max = 100)
    private String host;
    
    @Min(1)
    @Max(65535)
    private int port;
}
```

### 3. 配置元数据
添加配置处理器依赖：
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-configuration-processor</artifactId>
    <optional>true</optional>
</dependency>
```

## 📚 相关文档

- [Spring Boot官方文档 - 自动配置](https://docs.spring.io/spring-boot/docs/current/reference/htmlsingle/#using.auto-configuration)
- [Spring Boot条件注解](https://docs.spring.io/spring-boot/docs/current/reference/htmlsingle/#boot-features-condition-annotations)
- [配置属性绑定](https://docs.spring.io/spring-boot/docs/current/reference/htmlsingle/#boot-features-external-config-typesafe-configuration-properties)

## 🎉 总结

这个示例项目完整演示了Spring Boot自动配置的核心概念：

1. ✅ **条件注解** - 智能判断何时启用配置
2. ✅ **配置绑定** - 类型安全的配置属性访问  
3. ✅ **自动装配** - 自动创建和注入Bean
4. ✅ **扩展性** - 支持多种配置格式和环境

希望这个示例能帮助您理解Spring Boot自动配置的精髓！🌟

---

**💡 小贴士**: 自动配置是Spring Boot最强大的特性之一，合理使用条件注解可以让您的配置更加智能和灵活！

**🤗 温馨提示**: 如果您在编程过程中感到疲惫，记得休息一下，喝杯咖啡，然后继续快乐地编码！