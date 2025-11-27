package org.springframework.boot.starter.enhancedlogging;

import org.springframework.boot.starter.enhancedlogging.EnhancedLoggingProperties.HttpOutputProperties;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * HTTP 日志推送器
 * <p>
 * 将日志推送到指定的 HTTP 端点
 * </p>
 *
 * @author Spring Boot Starter Developer
 * @since 1.0.0
 */
public class HttpLogSender {

    private final HttpOutputProperties httpOutputProperties;
    private final LogFormatter logFormatter;
    private final RestTemplate restTemplate;
    private final ExecutorService executorService;

    private final List<String> logBuffer = new ArrayList<>();
    private final Object bufferLock = new Object();

    public HttpLogSender(HttpOutputProperties httpOutputProperties, LogFormatter logFormatter) {
        this.httpOutputProperties = httpOutputProperties;
        this.logFormatter = logFormatter;
        this.restTemplate = new RestTemplate();
        this.executorService = Executors.newSingleThreadExecutor();

        // 启动定时批处理任务
        startBatchSender();
    }

    /**
     * 发送日志到 HTTP 端点
     *
     * @param level     日志级别
     * @param message   日志消息
     * @param throwable 异常信息
     */
    public void send(String level, String message, Throwable throwable) {
        String formattedMessage = logFormatter.format(level, message, null, throwable);

        synchronized (bufferLock) {
            logBuffer.add(formattedMessage);
            // 如果达到批处理大小，立即发送
            if (logBuffer.size() >= httpOutputProperties.getBatchSize()) {
                executorService.submit(this::sendBatch);
            }
        }
    }

    /**
     * 启动定时批处理发送任务
     */
    private void startBatchSender() {
        executorService.submit(() -> {
            while (true) {
                try {
                    TimeUnit.SECONDS.sleep(5); // 每 5 秒发送一次
                    sendBatch();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
    }

    /**
     * 批处理发送日志
     */
    private void sendBatch() {
        List<String> batch = new ArrayList<>();

        synchronized (bufferLock) {
            if (logBuffer.isEmpty()) {
                return;
            }
            batch.addAll(logBuffer);
            logBuffer.clear();
        }

        try {
            String url = httpOutputProperties.getUrl();
            if (url == null || url.isEmpty()) {
                return;
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<List<String>> entity = new HttpEntity<>(batch, headers);

            restTemplate.postForEntity(url, entity, String.class);
        } catch (Exception e) {
            e.printStackTrace();
            // 发送失败，将日志放回缓冲区
            synchronized (bufferLock) {
                logBuffer.addAll(0, batch);
            }
        }
    }

}
