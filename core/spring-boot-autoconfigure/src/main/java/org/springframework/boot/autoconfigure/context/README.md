# ConfigSnapshotService

A Spring Boot auto-configuration module that logs a snapshot of the application configuration when the application starts.

## Features

- Automatically logs configuration snapshot on application startup
- Configurable logging destination (console or file)
- Selective property inclusion
- Graceful error handling

## Usage

1. Add the dependency to your project:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-autoconfigure</artifactId>
    <version>3.2.0</version>
</dependency>
```

2. Enable the config snapshot by adding the following property to your `application.properties` or `application.yml`:

```properties
spring.config-snapshot.enabled=true
```

## Configuration

### Properties

| Property | Description | Default Value |
|----------|-------------|---------------|
| `spring.config-snapshot.enabled` | Whether to enable configuration snapshot logging | `false` |
| `spring.config-snapshot.log-to` | Where to log the configuration snapshot. Can be "console" or "file" | `CONSOLE` |
| `spring.config-snapshot.include` | List of property keys to include in the snapshot. If empty, only active profiles will be logged | `[]` |

### Example Configuration

```properties
spring.config-snapshot.enabled=true
spring.config-snapshot.log-to=FILE
spring.config-snapshot.include=spring.application.name,spring.datasource.url,spring.cache.enabled
```

## Output

### Console Output

When `spring.config-snapshot.log-to=CONSOLE`, the configuration snapshot will be printed to the console in JSON format:

```json
{
  "activeProfiles": ["dev"],
  "properties": {
    "spring.application.name": "my-app",
    "spring.datasource.url": "jdbc:mysql://localhost:3306/mydb",
    "spring.cache.enabled": "true"
  }
}
```

### File Output

When `spring.config-snapshot.log-to=FILE`, the configuration snapshot will be written to a file named `config-snapshot-<timestamp>.json` in the current working directory.

## Building and Testing

To build the project:

```bash
./gradlew build
```

To run the tests:

```bash
./gradlew test --tests "org.springframework.boot.autoconfigure.context.ConfigSnapshotServiceTest"
```

## License

Apache License 2.0
