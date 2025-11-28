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

package com.example.redis.autoconfigure;

import com.example.redis.client.DemoRedisClient;
import com.example.redis.properties.RedisConnectionProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;

/**
 * Redis自动配置类
 * 演示了如何使用Spring Boot的条件注解来控制配置的启用
 * 
 * @ConditionalOnClass - 当类路径下存在指定类时才启用配置
 * @ConditionalOnProperty - 当配置文件中存在指定属性时才启用配置
 * @EnableConfigurationProperties - 启用配置属性绑定
 * @ConditionalOnMissingBean - 当容器中不存在指定Bean时才创建
 * 
 * @author 您的贴心小助手
 */
@AutoConfiguration  // 标记这是一个自动配置类
@ConditionalOnClass(DemoRedisClient.class)  // 只有当DemoRedisClient类存在时才启用
@ConditionalOnProperty(  // 只有当配置文件中demo.redis.enabled=true时才启用
    prefix = "demo.redis",
    name = "enabled",
    havingValue = "true",
    matchIfMissing = true  // 如果未配置，默认为true
)
@EnableConfigurationProperties(RedisConnectionProperties.class)  // 启用配置属性绑定
public class DemoRedisAutoConfiguration {

    private static final Logger logger = LoggerFactory.getLogger(DemoRedisAutoConfiguration.class);

    @Autowired
    private RedisConnectionProperties properties;

    /**
     * 创建Redis客户端Bean
     * 使用@ConditionalOnMissingBean确保只有在用户没有自定义Redis客户端时才创建
     */
    @Bean
    @ConditionalOnMissingBean(DemoRedisClient.class)  // 只有当容器中不存在DemoRedisClient时才创建
    public DemoRedisClient demoRedisClient() {
        logger.info("=== 开始创建DemoRedisClient Bean ===");
        logger.info("Redis配置信息: {}", properties);
        
        // 创建Redis客户端实例
        DemoRedisClient client = new DemoRedisClient(
            properties.getHost(),
            properties.getPort(),
            properties.getPassword(),
            properties.getTimeout(),
            properties.isSsl(),
            properties.getDatabase()
        );
        
        // 自动连接到Redis服务器
        client.connect();
        
        logger.info("=== DemoRedisClient Bean创建完成 ===");
        return client;
    }

    /**
     * 创建Redis连接池配置Bean（可选）
     */
    @Bean
    @ConditionalOnMissingBean(name = "redisConnectionPool")  // 只有当没有名为redisConnectionPool的Bean时才创建
    @ConditionalOnProperty(prefix = "demo.redis.pool", name = "enabled", havingValue = "true", matchIfMissing = false)
    public RedisConnectionPool redisConnectionPool() {
        logger.info("创建Redis连接池配置");
        return new RedisConnectionPool(properties.getMaxConnections());
    }

    /**
     * 配置类销毁时的清理工作
     */
    @PreDestroy
    public void destroy() {
        logger.info("DemoRedisAutoConfiguration配置类正在销毁...");
    }

    /**
     * 配置类初始化时的欢迎信息
     */
    @PostConstruct
    public void init() {
        logger.info("🎉 DemoRedisAutoConfiguration自动配置类初始化成功！");
        logger.info("📋 当前Redis配置: host={}, port={}, database={}", 
                   properties.getHost(), properties.getPort(), properties.getDatabase());
    }

    /**
     * 内部类：Redis连接池配置
     */
    public static class RedisConnectionPool {
        private final int maxConnections;

        public RedisConnectionPool(int maxConnections) {
            this.maxConnections = maxConnections;
        }

        public int getMaxConnections() {
            return maxConnections;
        }

        @Override
        public String toString() {
            return "RedisConnectionPool{maxConnections=" + maxConnections + '}';
        }
    }
}