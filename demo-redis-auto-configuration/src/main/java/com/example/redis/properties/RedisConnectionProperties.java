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

package com.example.redis.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Redis连接配置属性类
 * 通过@ConfigurationProperties将配置项绑定到application.properties或application.yml
 * 
 * @author 您的贴心小助手
 */
@ConfigurationProperties(prefix = "demo.redis")
public class RedisConnectionProperties {

    /**
     * Redis服务器主机地址
     */
    private String host = "localhost";

    /**
     * Redis服务器端口
     */
    private int port = 6379;

    /**
     * Redis连接密码
     */
    private String password = "";

    /**
     * 连接超时时间（毫秒）
     */
    private int timeout = 2000;

    /**
     * 连接池最大连接数
     */
    private int maxConnections = 10;

    /**
     * 是否启用SSL连接
     */
    private boolean ssl = false;

    /**
     * 数据库索引
     */
    private int database = 0;

    // ====== Getter和Setter方法 ======

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public int getTimeout() {
        return timeout;
    }

    public void setTimeout(int timeout) {
        this.timeout = timeout;
    }

    public int getMaxConnections() {
        return maxConnections;
    }

    public void setMaxConnections(int maxConnections) {
        this.maxConnections = maxConnections;
    }

    public boolean isSsl() {
        return ssl;
    }

    public void setSsl(boolean ssl) {
        this.ssl = ssl;
    }

    public int getDatabase() {
        return database;
    }

    public void setDatabase(int database) {
        this.database = database;
    }

    @Override
    public String toString() {
        return "RedisConnectionProperties{" +
                "host='" + host + '\'' +
                ", port=" + port +
                ", password='" + (password.isEmpty() ? "无" : "******") + '\'' +
                ", timeout=" + timeout +
                ", maxConnections=" + maxConnections +
                ", ssl=" + ssl +
                ", database=" + database +
                '}';
    }
}