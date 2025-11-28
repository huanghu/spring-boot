/*
 * Copyright 2024-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.example.redis.demo;

import com.example.redis.client.DemoRedisClient;
import com.example.redis.properties.RedisConnectionProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

/**
 * 示例应用类 - 演示自动配置的使用
 * 
 * 这个类展示了：
 * 1. Spring Boot应用如何自动加载我们的自动配置
 * 2. 如何使用自动注入的Redis客户端
 * 3. 如何访问配置属性
 * 
 * @author 您的贴心小助手
 */
@SpringBootApplication  // 启用Spring Boot自动配置
public class DemoRedisApplication {

    private static final Logger logger = LoggerFactory.getLogger(DemoRedisApplication.class);

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired(required = false)  // 可选注入，因为自动配置可能有条件
    private DemoRedisClient redisClient;

    @Autowired
    private RedisConnectionProperties redisProperties;

    public static void main(String[] args) {
        logger.info("🚀 启动DemoRedis应用...");
        SpringApplication.run(DemoRedisApplication.class, args);
        logger.info("✅ DemoRedis应用启动完成！");
    }

    /**
     * 命令行运行器，用于演示自动配置的功能
     */
    @Bean
    public CommandLineRunner demoRunner() {
        return args -> {
            logger.info("🎉 开始演示Redis自动配置功能！");
            
            // 显示配置属性
            logger.info("📋 当前Redis配置: {}", redisProperties);
            
            // 检查Redis客户端是否被自动配置
            if (redisClient != null) {
                logger.info("✨ Redis客户端已成功自动配置: {}", redisClient);
                
                // 演示Redis操作
                demonstrateRedisOperations();
            } else {
                logger.warn("⚠️ Redis客户端未被自动配置，请检查配置条件");
            }
            
            // 显示所有Bean信息
            displayBeanInformation();
            
            logger.info("🎊 Redis自动配置演示完成！");
        };
    }

    /**
     * 演示Redis操作
     */
    private void demonstrateRedisOperations() {
        logger.info("🔧 开始演示Redis操作...");
        
        try {
            // 执行一些Redis命令
            String result1 = redisClient.executeCommand("SET mykey 'Hello Redis!'");
            logger.info("SET命令结果: {}", result1);
            
            String result2 = redisClient.executeCommand("GET mykey");
            logger.info("GET命令结果: {}", result2);
            
            String result3 = redisClient.executeCommand("INCR counter");
            logger.info("INCR命令结果: {}", result3);
            
            // 显示连接统计
            logger.info("📊 {}", redisClient.getStats());
            logger.info("🔗 {}", redisClient.getConnectionInfo());
            
        } catch (Exception e) {
            logger.error("Redis操作失败: {}", e.getMessage(), e);
        }
        
        logger.info("✅ Redis操作演示完成！");
    }

    /**
     * 显示Spring容器中的Bean信息
     */
    private void displayBeanInformation() {
        logger.info("📦 Spring容器中的Bean信息:");
        
        String[] beanNames = applicationContext.getBeanDefinitionNames();
        logger.info("容器中共有 {} 个Bean:", beanNames.length);
        
        for (String beanName : beanNames) {
            Object bean = applicationContext.getBean(beanName);
            logger.info("  - Bean名称: {}, 类型: {}", beanName, bean.getClass().getSimpleName());
        }
        
        // 特别显示我们的Redis相关Bean
        if (applicationContext.containsBean("demoRedisClient")) {
            logger.info("🎯 找到DemoRedisClient Bean！自动配置成功！");
        }
        
        if (applicationContext.containsBean("redisConnectionPool")) {
            logger.info("🎯 找到RedisConnectionPool Bean！连接池配置已启用！");
        }
    }

    /**
     * 自定义组件，演示如何注入Redis客户端
     */
    @Component
    public static class RedisService {

        private static final Logger logger = LoggerFactory.getLogger(RedisService.class);

        @Autowired(required = false)
        private DemoRedisClient redisClient;

        /**
         * 服务初始化方法
         */
        @PostConstruct
        public void init() {
            logger.info("🎈 RedisService初始化...");
            if (redisClient != null) {
                logger.info("🎈 Redis客户端已注入: {}", redisClient);
                performServiceOperations();
            } else {
                logger.info("🎈 Redis客户端未注入，可能是自动配置条件未满足");
            }
        }

        /**
         * 执行服务操作
         */
        public void performServiceOperations() {
            logger.info("🔧 执行Redis服务操作...");
            
            if (redisClient != null && redisClient.isConnected()) {
                String result = redisClient.executeCommand("SET service_key 'Service Data'");
                logger.info("服务操作结果: {}", result);
            }
        }

        /**
         * 获取Redis客户端
         */
        public DemoRedisClient getRedisClient() {
            return redisClient;
        }
    }
}