package com.example.customservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.customservice.core.CustomServiceClient;

@SpringBootApplication
public class ExampleCustomServiceApplication implements CommandLineRunner {

    @Autowired
    private CustomServiceClient customServiceClient;

    public static void main(String[] args) {
        SpringApplication.run(ExampleCustomServiceApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        // 使用自定义服务客户端发送请求
        String response = customServiceClient.sendRequest("Hello, Custom Service!");
        System.out.println("Response from custom service: " + response);

        // 检查自定义服务的健康状态
        String healthStatus = customServiceClient.getHealthStatus();
        System.out.println("Health status of custom service: " + healthStatus);
    }
}
