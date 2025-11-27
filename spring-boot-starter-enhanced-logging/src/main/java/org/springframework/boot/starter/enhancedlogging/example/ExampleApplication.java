package org.springframework.boot.starter.enhancedlogging.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.starter.enhancedlogging.EnhancedLogger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;

/**
 * 示例应用主类
 */
@SpringBootApplication
public class ExampleApplication implements CommandLineRunner {

    private final EnhancedLogger logger;

    @Autowired
    public ExampleApplication(EnhancedLogger logger) {
        this.logger = logger;
    }

    public static void main(String[] args) {
        SpringApplication.run(ExampleApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        logger.info("示例应用启动成功");
        logger.debug("这是一条调试日志");
        logger.warn("这是一条警告日志");
        logger.error("这是一条错误日志", new RuntimeException("示例异常"));
    }
}
