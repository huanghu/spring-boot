/*
 * Copyright 2023 the original author or authors.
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

package org.springframework.boot.enhanced.logging.output;

import org.slf4j.event.Level;
import org.springframework.http.*;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.io.StringWriter;
import java.io.PrintWriter;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * HTTP日志推送实现类
 * 将日志推送到指定的HTTP端点
 *
 * @author <a href="mailto:huanghu@example.com">Huang Hu</a>
 * @since 1.0.0
 */
public class HttpLogSender implements LogOutputter {

    private static final String TYPE = "http";
    private static final String CONFIG_ENDPOINT = "endpoint";
    private static final String CONFIG_CONNECT_TIMEOUT = "connectTimeout";
    private static final String CONFIG_READ_TIMEOUT = "readTimeout";
    private static final String CONFIG_BATCH_SIZE = "batchSize";
    private static final String CONFIG_BATCH_INTERVAL = "batchInterval";
    private static final String CONFIG_RETRY_COUNT = "retryCount";
    private static final String CONFIG_RETRY_DELAY = "retryDelay";
    private static final String CONFIG_AUTHORIZATION = "authorization";
    private static final String CONFIG_CONTENT_TYPE = "contentType";

    private static final int DEFAULT_CONNECT_TIMEOUT = 5000; // 5秒
    private static final int DEFAULT_READ_TIMEOUT = 10000; // 10秒
    private static final int DEFAULT_BATCH_SIZE = 100;
    private static final long DEFAULT_BATCH_INTERVAL = 5000; // 5秒
    private static final int DEFAULT_RETRY_COUNT = 3;
    private static final long DEFAULT_RETRY_DELAY = 1000; // 1秒
    private static final String DEFAULT_CONTENT_TYPE = MediaType.APPLICATION_JSON_VALUE;

    private String endpoint;
    private int connectTimeout = DEFAULT_CONNECT_TIMEOUT;
    private int readTimeout = DEFAULT_READ_TIMEOUT;
    private int batchSize = DEFAULT_BATCH_SIZE;
    private long batchInterval = DEFAULT_BATCH_INTERVAL;
    private int retryCount = DEFAULT_RETRY_COUNT;
    private long retryDelay = DEFAULT_RETRY_DELAY;
    private String authorization;
    private String contentType = DEFAULT_CONTENT_TYPE;

    private RestTemplate restTemplate;
    private BlockingQueue<Map<String, Object>> logQueue;
    private ScheduledExecutorService scheduler;
    private AtomicBoolean initialized = new AtomicBoolean(false);
    private AtomicBoolean running = new AtomicBoolean(false);
    private AtomicInteger failedCount = new AtomicInteger(0);

    @Override
    public void initialize(OutputterConfig config) {
        if (initialized.get()) {
            return;
        }

        if (config == null) {
            throw new IllegalArgumentException("OutputterConfig is required for HttpLogSender");
        }

        // 解析配置
        endpoint = config.getProperty(CONFIG_ENDPOINT);
        if (!StringUtils.hasText(endpoint)) {
            throw new IllegalArgumentException("HTTP endpoint is required for HttpLogSender");
        }

        if (StringUtils.hasText(config.getProperty(CONFIG_CONNECT_TIMEOUT))) {
            connectTimeout = Integer.parseInt(config.getProperty(CONFIG_CONNECT_TIMEOUT));
        }
        if (StringUtils.hasText(config.getProperty(CONFIG_READ_TIMEOUT))) {
            readTimeout = Integer.parseInt(config.getProperty(CONFIG_READ_TIMEOUT));
        }
        if (StringUtils.hasText(config.getProperty(CONFIG_BATCH_SIZE))) {
            batchSize = Integer.parseInt(config.getProperty(CONFIG_BATCH_SIZE));
        }
        if (StringUtils.hasText(config.getProperty(CONFIG_BATCH_INTERVAL))) {
            batchInterval = Long.parseLong(config.getProperty(CONFIG_BATCH_INTERVAL));
        }
        if (StringUtils.hasText(config.getProperty(CONFIG_RETRY_COUNT))) {
            retryCount = Integer.parseInt(config.getProperty(CONFIG_RETRY_COUNT));
        }
        if (StringUtils.hasText(config.getProperty(CONFIG_RETRY_DELAY))) {
            retryDelay = Long.parseLong(config.getProperty(CONFIG_RETRY_DELAY));
        }
        authorization = config.getProperty(CONFIG_AUTHORIZATION);
        if (StringUtils.hasText(config.getProperty(CONFIG_CONTENT_TYPE))) {
            contentType = config.getProperty(CONFIG_CONTENT_TYPE);
        }

        // 初始化RestTemplate
        restTemplate = new RestTemplate();
        restTemplate.getInterceptors().add((request, body, execution) -> {
            if (StringUtils.hasText(authorization)) {
                request.getHeaders().set(HttpHeaders.AUTHORIZATION, authorization);
            }
            request.getHeaders().set(HttpHeaders.CONTENT_TYPE, contentType);
            return execution.execute(request, body);
        });

        // 初始化日志队列
        logQueue = new LinkedBlockingQueue<>();

        // 初始化调度器
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread thread = new Thread(r, "http-log-sender");
            thread.setDaemon(true);
            return thread;
        });

        // 启动批量发送任务
        scheduler.scheduleWithFixedDelay(this::sendBatchLogs, batchInterval, batchInterval, TimeUnit.MILLISECONDS);

        initialized.set(true);
        running.set(true);
    }

    @Override
    public void output(Level level, String message, String formattedMessage) {
        if (!isAvailable()) {
            return;
        }

        Map<String, Object> logData = new HashMap<>();
        logData.put("level", level.name());
        logData.put("message", message);
        logData.put("formattedMessage", formattedMessage);
        logData.put("timestamp", System.currentTimeMillis());

        try {
            logQueue.put(logData);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Failed to put log into queue: " + e.getMessage());
        }
    }

    @Override
    public void output(Level level, String message, String formattedMessage, Throwable throwable) {
        if (!isAvailable()) {
            return;
        }

        Map<String, Object> logData = new HashMap<>();
        logData.put("level", level.name());
        logData.put("message", message);
        logData.put("formattedMessage", formattedMessage);
        logData.put("timestamp", System.currentTimeMillis());

        if (throwable != null) {
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            throwable.printStackTrace(pw);
            logData.put("stackTrace", sw.toString());
            logData.put("exception", throwable.getClass().getName());
            logData.put("exceptionMessage", throwable.getMessage());
        }

        try {
            logQueue.put(logData);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Failed to put log into queue: " + e.getMessage());
        }
    }

    /**
     * 批量发送日志
     */
    private void sendBatchLogs() {
        if (!running.get()) {
            return;
        }

        int batchCount = Math.min(logQueue.size(), batchSize);
        if (batchCount == 0) {
            return;
        }

        Map<String, Object>[] logs = new Map[batchCount];
        for (int i = 0; i < batchCount; i++) {
            logs[i] = logQueue.poll();
        }

        if (logs.length == 0) {
            return;
        }

        boolean success = false;
        for (int retry = 0; retry <= retryCount; retry++) {
            try {
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.parseMediaType(contentType));
                if (StringUtils.hasText(authorization)) {
                    headers.set(HttpHeaders.AUTHORIZATION, authorization);
                }

                HttpEntity<Map<String, Object>[]> requestEntity = new HttpEntity<>(logs, headers);
                ResponseEntity<String> response = restTemplate.exchange(
                        endpoint,
                        HttpMethod.POST,
                        requestEntity,
                        String.class
                );

                if (response.getStatusCode().is2xxSuccessful()) {
                    success = true;
                    failedCount.set(0);
                    break;
                } else {
                    System.err.println("HTTP log send failed with status: " + response.getStatusCode() + ", retry: " + retry);
                }
            } catch (Exception e) {
                System.err.println("HTTP log send failed: " + e.getMessage() + ", retry: " + retry);
                if (retry < retryCount) {
                    try {
                        Thread.sleep(retryDelay * (retry + 1)); // 指数退避
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }

        if (!success) {
            failedCount.incrementAndGet();
            System.err.println("HTTP log send failed after " + retryCount + " retries");
            // 失败的日志可以考虑存储到本地文件，待后续重试
        }
    }

    @Override
    public boolean isAvailable() {
        return initialized.get() && running.get() && restTemplate != null;
    }

    @Override
    public void close() {
        if (initialized.getAndSet(false)) {
            running.set(false);

            // 发送剩余日志
            sendBatchLogs();

            // 关闭调度器
            if (scheduler != null) {
                scheduler.shutdown();
                try {
                    if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                        scheduler.shutdownNow();
                    }
                } catch (InterruptedException e) {
                    scheduler.shutdownNow();
                    Thread.currentThread().interrupt();
                }
            }

            // 清空队列
            logQueue.clear();
        }
    }

    @Override
    public String getType() {
        return TYPE;
    }

    // Getters and Setters
    public String getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public int getConnectTimeout() {
        return connectTimeout;
    }

    public void setConnectTimeout(int connectTimeout) {
        this.connectTimeout = connectTimeout;
    }

    public int getReadTimeout() {
        return readTimeout;
    }

    public void setReadTimeout(int readTimeout) {
        this.readTimeout = readTimeout;
    }

    public int getBatchSize() {
        return batchSize;
    }

    public void setBatchSize(int batchSize) {
        this.batchSize = batchSize;
    }

    public long getBatchInterval() {
        return batchInterval;
    }

    public void setBatchInterval(long batchInterval) {
        this.batchInterval = batchInterval;
    }

    public int getRetryCount() {
        return retryCount;
    }

    public void setRetryCount(int retryCount) {
        this.retryCount = retryCount;
    }

    public long getRetryDelay() {
        return retryDelay;
    }

    public void setRetryDelay(long retryDelay) {
        this.retryDelay = retryDelay;
    }

    public String getAuthorization() {
        return authorization;
    }

    public void setAuthorization(String authorization) {
        this.authorization = authorization;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public int getFailedCount() {
        return failedCount.get();
    }

    public int getQueueSize() {
        return logQueue.size();
    }

    /**
     * 创建HTTP日志发送器配置
     *
     * @param endpoint HTTP端点
     * @return 配置对象
     */
    public static OutputterConfig createConfig(String endpoint) {
        DefaultOutputterConfig config = new DefaultOutputterConfig();
        config.setProperty(CONFIG_ENDPOINT, endpoint);
        return config;
    }

    /**
     * 默认输出器配置实现类
     */
    private static class DefaultOutputterConfig implements OutputterConfig {

        private final Map<String, String> properties = new HashMap<>();

        @Override
        public String getProperty(String key) {
            return properties.get(key);
        }

        @Override
        public String getProperty(String key, String defaultValue) {
            return properties.getOrDefault(key, defaultValue);
        }

        @Override
        public void setProperty(String key, String value) {
            if (key != null) {
                properties.put(key, value);
            }
        }
    }

    @Override
    public String toString() {
        return "HttpLogSender{" +
               "type='" + TYPE + '\'' +
               ", endpoint='" + endpoint + '\'' +
               ", connectTimeout=" + connectTimeout +
               ", readTimeout=" + readTimeout +
               ", batchSize=" + batchSize +
               ", batchInterval=" + batchInterval +
               ", retryCount=" + retryCount +
               ", retryDelay=" + retryDelay +
               ", authorization='" + authorization + '\'' +
               ", contentType='" + contentType + '\'' +
               ", initialized=" + initialized.get() +
               ", running=" + running.get() +
               ", failedCount=" + failedCount.get() +
               ", queueSize=" + logQueue.size() +
               '}';
    }
}
