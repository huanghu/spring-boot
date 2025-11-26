package com.example.enhancedlogging.limiter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 日志限流器
 * 提供基于QPS和采样率的日志限流功能
 * 
 * @author Spring Boot Enhanced Logging Team
 * @version 1.0.0
 */
public class LoggingRateLimiter {
    
    private static final Logger logger = LoggerFactory.getLogger(LoggingRateLimiter.class);
    
    private final boolean enabled;
    private final int maxQps;
    private final double samplingRate;
    private final boolean resetOnNewSecond;
    
    // QPS限流相关
    private final AtomicLong currentSecond;
    private final AtomicLong currentQps;
    private final Lock qpsLock;
    
    // 采样相关
    private final AtomicLong logCounter;
    
    /**
     * 构造函数
     * 
     * @param enabled 是否启用限流
     * @param maxQps 最大QPS，小于等于0表示不限制
     * @param samplingRate 采样率，范围0.0-1.0
     * @param resetOnNewSecond 是否在新秒开始时重置QPS计数
     */
    public LoggingRateLimiter(boolean enabled, int maxQps, double samplingRate, boolean resetOnNewSecond) {
        this.enabled = enabled;
        this.maxQps = maxQps;
        this.samplingRate = samplingRate;
        this.resetOnNewSecond = resetOnNewSecond;
        
        this.currentSecond = new AtomicLong(System.currentTimeMillis() / 1000);
        this.currentQps = new AtomicLong(0);
        this.qpsLock = new ReentrantLock();
        this.logCounter = new AtomicLong(0);
        
        logger.info("LoggingRateLimiter initialized - enabled: {}, maxQps: {}, samplingRate: {}, resetOnNewSecond: {}",
                enabled, maxQps, samplingRate, resetOnNewSecond);
    }
    
    /**
     * 检查是否允许记录日志
     * 
     * @return true表示允许记录，false表示被限流
     */
    public boolean allowLog() {
        if (!enabled) {
            return true;
        }
        
        // 检查QPS限流
        if (maxQps > 0 && !checkQpsLimit()) {
            return false;
        }
        
        // 检查采样率
        return checkSamplingRate();
    }
    
    /**
     * 检查QPS限流
     * 
     * @return true表示QPS未超限，false表示超限
     */
    private boolean checkQpsLimit() {
        long currentTime = System.currentTimeMillis() / 1000;
        long currentSecondValue = currentSecond.get();
        
        // 检查是否需要重置QPS计数
        if (resetOnNewSecond && currentTime > currentSecondValue) {
            qpsLock.lock();
            try {
                // 双重检查
                if (currentTime > currentSecond.get()) {
                    currentSecond.set(currentTime);
                    currentQps.set(0);
                }
            } finally {
                qpsLock.unlock();
            }
        }
        
        // 增加QPS计数
        long qps = currentQps.incrementAndGet();
        
        // 检查是否超过QPS限制
        boolean allowed = qps <= maxQps;
        
        if (!allowed && logger.isDebugEnabled()) {
            logger.debug("QPS limit exceeded - current: {}, max: {}", qps, maxQps);
        }
        
        return allowed;
    }
    
    /**
     * 检查采样率
     * 
     * @return true表示采样通过，false表示被采样过滤
     */
    private boolean checkSamplingRate() {
        if (samplingRate >= 1.0) {
            // 采样率为1.0，全部通过
            return true;
        }
        
        if (samplingRate <= 0.0) {
            // 采样率为0.0，全部拒绝
            return false;
        }
        
        // 使用计数器实现采样
        long counter = logCounter.incrementAndGet();
        
        // 计算是否通过采样
        boolean sampled = (counter % Math.round(1.0 / samplingRate)) == 0;
        
        if (!sampled && logger.isTraceEnabled()) {
            logger.trace("Sampling filtered - counter: {}, samplingRate: {}", counter, samplingRate);
        }
        
        return sampled;
    }
    
    /**
     * 获取当前QPS
     * 
     * @return 当前QPS
     */
    public long getCurrentQps() {
        return currentQps.get();
    }
    
    /**
     * 获取最大QPS
     * 
     * @return 最大QPS
     */
    public int getMaxQps() {
        return maxQps;
    }
    
    /**
     * 获取采样率
     * 
     * @return 采样率
     */
    public double getSamplingRate() {
        return samplingRate;
    }
    
    /**
     * 是否启用限流
     * 
     * @return true表示启用，false表示禁用
     */
    public boolean isEnabled() {
        return enabled;
    }
    
    /**
     * 重置限流器状态
     * 清除QPS计数器和采样计数器
     */
    public void reset() {
        currentSecond.set(System.currentTimeMillis() / 1000);
        currentQps.set(0);
        logCounter.set(0);
        
        logger.debug("LoggingRateLimiter reset completed");
    }
    
    /**
     * 获取限流器状态信息
     * 
     * @return 状态信息映射
     */
    public java.util.Map<String, Object> getStatus() {
        java.util.Map<String, Object> status = new java.util.HashMap<>();
        status.put("enabled", enabled);
        status.put("maxQps", maxQps);
        status.put("currentQps", getCurrentQps());
        status.put("samplingRate", samplingRate);
        status.put("resetOnNewSecond", resetOnNewSecond);
        status.put("logCounter", logCounter.get());
        return status;
    }
    
    /**
     * 创建限流器构建器
     * 
     * @return 限流器构建器
     */
    public static Builder builder() {
        return new Builder();
    }
    
    /**
     * 限流器构建器
     */
    public static class Builder {
        private boolean enabled = true;
        private int maxQps = 0;
        private double samplingRate = 1.0;
        private boolean resetOnNewSecond = true;
        
        public Builder enabled(boolean enabled) {
            this.enabled = enabled;
            return this;
        }
        
        public Builder maxQps(int maxQps) {
            this.maxQps = maxQps;
            return this;
        }
        
        public Builder samplingRate(double samplingRate) {
            this.samplingRate = samplingRate;
            return this;
        }
        
        public Builder resetOnNewSecond(boolean resetOnNewSecond) {
            this.resetOnNewSecond = resetOnNewSecond;
            return this;
        }
        
        public LoggingRateLimiter build() {
            return new LoggingRateLimiter(enabled, maxQps, samplingRate, resetOnNewSecond);
        }
    }
}