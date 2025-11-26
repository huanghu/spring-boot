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

/**
 * 日志限流器接口
 * 定义了日志限流的基本方法
 *
 * @author <a href="mailto:huanghu@example.com">Huang Hu</a>
 * @since 1.0.0
 */
public interface LoggingRateLimiter {

    /**
     * 初始化限流配置
     *
     * @param qps          每秒查询率限制
     * @param samplingRate 采样率 (0.0 - 1.0)
     */
    void initialize(double qps, double samplingRate);

    /**
     * 检查是否允许记录日志
     *
     * @param level   日志级别
     * @param logger  日志记录器名称
     * @param message 日志消息
     * @return 是否允许记录日志
     */
    boolean isAllowed(Level level, String logger, String message);

    /**
     * 检查是否允许记录日志（带有异常信息）
     *
     * @param level     日志级别
     * @param logger    日志记录器名称
     * @param message   日志消息
     * @param throwable 异常信息
     * @return 是否允许记录日志
     */
    boolean isAllowed(Level level, String logger, String message, Throwable throwable);

    /**
     * 获取当前 QPS
     *
     * @return 当前 QPS
     */
    double getCurrentQps();

    /**
     * 获取当前采样率
     *
     * @return 当前采样率
     */
    double getCurrentSamplingRate();

    /**
     * 设置 QPS 限制
     *
     * @param qps QPS 限制
     */
    void setQps(double qps);

    /**
     * 设置采样率
     *
     * @param samplingRate 采样率 (0.0 - 1.0)
     */
    void setSamplingRate(double samplingRate);

    /**
     * 重置限流器
     */
    void reset();

    /**
     * 获取限流统计信息
     *
     * @return 限流统计信息
     */
    RateLimiterStats getStats();

    /**
     * 限流统计信息接口
     */
    interface RateLimiterStats {

        /**
         * 获取总请求数
         *
         * @return 总请求数
         */
        long getTotalRequests();

        /**
         * 获取允许的请求数
         *
         * @return 允许的请求数
         */
        long getAllowedRequests();

        /**
         * 获取拒绝的请求数
         *
         * @return 拒绝的请求数
         */
        long getRejectedRequests();

        /**
         * 获取限流比率
         *
         * @return 限流比率
         */
        double getRejectionRate();
    }
}
