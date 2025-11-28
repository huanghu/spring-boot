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

package com.example.redis.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 模拟Redis客户端类 - 第三方服务连接对象
 * 这个类模拟了与Redis服务器的连接
 * 
 * @author 您的贴心小助手
 */
public class DemoRedisClient {

    private static final Logger logger = LoggerFactory.getLogger(DemoRedisClient.class);

    private final String host;
    private final int port;
    private final String password;
    private final int timeout;
    private final boolean ssl;
    private final int database;

    private boolean connected = false;
    private int connectionCount = 0;

    public DemoRedisClient(String host, int port, String password, int timeout, boolean ssl, int database) {
        this.host = host;
        this.port = port;
        this.password = password;
        this.timeout = timeout;
        this.ssl = ssl;
        this.database = database;
        logger.info("创建DemoRedisClient实例，连接参数: host={}, port={}, ssl={}, database={}", 
                   host, port, ssl, database);
    }

    /**
     * 连接到Redis服务器
     */
    public void connect() {
        logger.info("正在连接到Redis服务器 {}:{}", host, port);
        
        // 模拟连接过程
        try {
            Thread.sleep(100); // 模拟网络延迟
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // 模拟连接验证
        if (password != null && !password.isEmpty()) {
            logger.info("使用密码进行身份验证");
        }

        if (ssl) {
            logger.info("使用SSL加密连接");
        }

        connected = true;
        connectionCount++;
        logger.info("成功连接到Redis数据库 {}，这是第{}次连接", database, connectionCount);
    }

    /**
     * 断开连接
     */
    public void disconnect() {
        if (connected) {
            logger.info("正在断开与Redis服务器的连接");
            connected = false;
            logger.info("Redis连接已关闭");
        }
    }

    /**
     * 执行Redis命令
     */
    public String executeCommand(String command) {
        if (!connected) {
            throw new IllegalStateException("Redis客户端未连接");
        }

        logger.debug("执行Redis命令: {}", command);
        
        // 模拟命令执行
        try {
            Thread.sleep(50); // 模拟执行时间
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // 返回模拟结果
        return "OK - 命令执行成功: " + command;
    }

    /**
     * 检查连接状态
     */
    public boolean isConnected() {
        return connected;
    }

    /**
     * 获取连接信息
     */
    public String getConnectionInfo() {
        return String.format("Redis连接[host=%s, port=%d, database=%d, ssl=%s, connected=%s]", 
                           host, port, database, ssl, connected);
    }

    /**
     * 获取统计信息
     */
    public String getStats() {
        return String.format("连接统计[总连接次数: %d, 当前状态: %s]", connectionCount, 
                           connected ? "已连接" : "未连接");
    }

    @Override
    public String toString() {
        return "DemoRedisClient{" +
                "host='" + host + '\'' +
                ", port=" + port +
                ", database=" + database +
                ", ssl=" + ssl +
                ", connected=" + connected +
                '}';
    }
}