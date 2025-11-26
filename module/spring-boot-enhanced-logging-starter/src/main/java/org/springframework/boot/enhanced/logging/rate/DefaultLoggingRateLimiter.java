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

package org.springframework.boot.enhanced.logging.rate;

import org.slf4j.event.Level;
import org.springframework.util.Assert;

import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 默认日志限流器实现类
 * 提供基于令牌桶算法的日志限流功能
 *
 * @author <a href="mailto:huanghu@example.com">Huang Hu</a>
 * @since 1.0.0
 */
public class DefaultLoggingRateLimiter implements LoggingRateLimiter {

    private static final double DEFAULT_QPS = 1000.0;
    private static final double DEFAULT_SAMPLING_RATE = 1.0;
    private static final long RESERVOIR_SIZE = 10000;

    private double qps = DEFAULT_QPS;
    private double samplingRate = DEFAULT_SAMPLING_RATE;

    // 令牌桶相关
    private double tokensPerMillisecond;
    private double currentTokens;
    private long lastRefillTime;
    private final ReentrantLock lock = new ReentrantLock();

    // 统计信息
    private final AtomicLong totalRequests = new AtomicLong(0);
    private final AtomicLong allowedRequests = new AtomicLong(0);
    private final AtomicLong rejectedRequests = new AtomicLong(0);

    /**
     * 构造函数
     */
    public DefaultLoggingRateLimiter() {
        initialize(DEFAULT_QPS, DEFAULT_SAMPLING_RATE);
    }

    @Override
    public void initialize(double qps, double samplingRate) {
        Assert.isTrue(qps > 0, "QPS must be greater than 0");
        Assert.isTrue(samplingRate >= 0.0 && samplingRate <= 1.0, 
                     "Sampling rate must be between 0.0 and 1.0");

        this.qps = qps;
        this.samplingRate = samplingRate;
        this.tokensPerMillisecond = qps / 1000.0;
        this.currentTokens = RESERVOIR_SIZE;
        this.lastRefillTime = System.currentTimeMillis();
    }

    @Override
    public boolean isAllowed(Level level, String logger, String message) {
        return isAllowedInternal(level, logger, message, null);
    }

    @Override
    public boolean isAllowed(Level level, String logger, String message, Throwable throwable) {
        return isAllowedInternal(level, logger, message, throwable);
    }

    /**
     * 内部检查方法
     *
     * @param level     日志级别
     * @param logger    日志记录器名称
     * @param message   日志消息
     * @param throwable 异常信息
     * @return 是否允许记录日志
     */
    private boolean isAllowedInternal(Level level, String logger, String message, Throwable throwable) {
        totalRequests.incrementAndGet();

        // 采样率检查
        if (samplingRate < 1.0 && Math.random() > samplingRate) {
            rejectedRequests.incrementAndGet();
            return false;
        }

        // QPS 限流检查
        if (qps > 0) {
            lock.lock();
            try {
                refillTokens();
                if (currentTokens >= 1.0) {
                    currentTokens -= 1.0;
                    allowedRequests.incrementAndGet();
                    return true;
                } else {
                    rejectedRequests.incrementAndGet();
                    return false;
                }
            } finally {
                lock.unlock();
            }
        }

        allowedRequests.incrementAndGet();
        return true;
    }

    /**
     * 补充令牌
     */
    private void refillTokens() {
        long now = System.currentTimeMillis();
        if (now <= lastRefillTime) {
            return;
        }

        double tokensToAdd = (now - lastRefillTime) * tokensPerMillisecond;
        currentTokens = Math.min(currentTokens + tokensToAdd, RESERVOIR_SIZE);
        lastRefillTime = now;
    }

    @Override
    public double getCurrentQps() {
        return qps;
    }

    @Override
    public double getCurrentSamplingRate() {
        return samplingRate;
    }

    @Override
    public void setQps(double qps) {
        Assert.isTrue(qps > 0, "QPS must be greater than 0");
        this.qps = qps;
        this.tokensPerMillisecond = qps / 1000.0;
    }

    @Override
    public void setSamplingRate(double samplingRate) {
        Assert.isTrue(samplingRate >= 0.0 && samplingRate <= 1.0, 
                     "Sampling rate must be between 0.0 and 1.0");
        this.samplingRate = samplingRate;
    }

    @Override
    public void reset() {
        lock.lock();
        try {
            this.currentTokens = RESERVOIR_SIZE;
            this.lastRefillTime = System.currentTimeMillis();
            this.totalRequests.set(0);
            this.allowedRequests.set(0);
            this.rejectedRequests.set(0);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public RateLimiterStats getStats() {
        return new DefaultRateLimiterStats();
    }

    /**
     * 默认限流统计信息实现类
     */
    private class DefaultRateLimiterStats implements RateLimiterStats {

        @Override
        public long getTotalRequests() {
            return totalRequests.get();
        }

        @Override
        public long getAllowedRequests() {
            return allowedRequests.get();
        }

        @Override
        public long getRejectedRequests() {
            return rejectedRequests.get();
        }

        @Override
        public double getRejectionRate() {
            long total = getTotalRequests();
            if (total == 0) {
                return 0.0;
            }
            return (double) getRejectedRequests() / total;
        }

        @Override
        public String toString() {
            return "RateLimiterStats{" +
                   "totalRequests=" + getTotalRequests() +
                   ", allowedRequests=" + getAllowedRequests() +
                   ", rejectedRequests=" + getRejectedRequests() +
                   ", rejectionRate=" + String.format("%.2f%%", getRejectionRate() * 100) +
                   '}';
        }
    }

    @Override
    public String toString() {
        return "DefaultLoggingRateLimiter{" +
               "qps=" + qps +
               ", samplingRate=" + samplingRate +
               ", currentTokens=" + currentTokens +
               ", lastRefillTime=" + lastRefillTime +
               ", stats=" + getStats() +
               '}';
    }
}
