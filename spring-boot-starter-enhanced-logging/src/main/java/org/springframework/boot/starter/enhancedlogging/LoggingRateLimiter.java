package org.springframework.boot.starter.enhancedlogging;

import org.springframework.boot.starter.enhancedlogging.EnhancedLoggingProperties.RateLimiterProperties;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 日志限流器
 * <p>
 * 实现日志的 QPS 限制和采样率控制
 * </p>
 *
 * @author Spring Boot Starter Developer
 * @since 1.0.0
 */
public class LoggingRateLimiter {

    private final RateLimiterProperties rateLimiterProperties;

    // QPS 限流相关
    private final AtomicInteger requestCount = new AtomicInteger(0);
    private final AtomicLong lastSecond = new AtomicLong(System.currentTimeMillis() / 1000);

    public LoggingRateLimiter(RateLimiterProperties rateLimiterProperties) {
        this.rateLimiterProperties = rateLimiterProperties;
    }

    /**
     * 检查是否允许输出日志
     *
     * @return true 允许输出，false 不允许
     */
    public boolean isAllowed() {
        if (!rateLimiterProperties.isEnabled()) {
            return true;
        }

        // 检查采样率
        if (!checkSampleRate()) {
            return false;
        }

        // 检查 QPS 限制
        return checkQpsLimit();
    }

    /**
     * 检查采样率
     *
     * @return true 允许采样，false 不允许
     */
    private boolean checkSampleRate() {
        double sampleRate = rateLimiterProperties.getSampleRate();
        if (sampleRate >= 1.0) {
            return true;
        }
        if (sampleRate <= 0.0) {
            return false;
        }
        return Math.random() <= sampleRate;
    }

    /**
     * 检查 QPS 限制
     *
     * @return true 允许输出，false 不允许
     */
    private boolean checkQpsLimit() {
        double qps = rateLimiterProperties.getQps();
        if (qps <= 0.0) {
            return false;
        }

        long currentSecond = System.currentTimeMillis() / 1000;
        long previousSecond = lastSecond.get();

        if (currentSecond != previousSecond) {
            if (lastSecond.compareAndSet(previousSecond, currentSecond)) {
                requestCount.set(0);
            }
        }

        return requestCount.incrementAndGet() <= qps;
    }

}
