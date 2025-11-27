package org.springframework.boot.starter.enhancedlogging.example;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.boot.starter.enhancedlogging.EnhancedLogger;

/**
 * 示例 Controller，展示如何使用增强型日志系统
 */
@RestController
public class ExampleController {

    private final EnhancedLogger logger;

    @Autowired
    public ExampleController(EnhancedLogger logger) {
        this.logger = logger;
    }

    /**
     * 示例 GET 请求
     */
    @GetMapping("/hello")
    public String hello(String name) {
        logger.info("处理 hello 请求，name: {}", name);
        return "Hello, " + name + "!";
    }

    /**
     * 示例 POST 请求，包含敏感信息
     */
    @PostMapping("/login")
    public String login(@RequestBody LoginRequest request) {
        logger.info("处理 login 请求，username: {}, password: {}", request.getUsername(), request.getPassword());
        return "登录成功";
    }

    /**
     * 登录请求体
     */
    public static class LoginRequest {
        private String username;
        private String password;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}
