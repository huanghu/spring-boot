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

package org.springframework.boot.enhanced.logging.formatter;

import org.slf4j.event.Level;

import java.util.Map;

/**
 * 日志格式化接口
 * 定义了日志格式化的基本方法
 *
 * @author <a href="mailto:huanghu@example.com">Huang Hu</a>
 * @since 1.0.0
 */
public interface LogFormatter {

    /**
     * 格式化日志消息
     *
     * @param level     日志级别
     * @param message   日志消息
     * @param mdcData   MDC 数据
     * @param timestamp 时间戳
     * @param thread    线程名
     * @param logger    日志记录器名称
     * @return 格式化后的日志字符串
     */
    String format(Level level, String message, Map<String, String> mdcData, 
                  long timestamp, String thread, String logger);

    /**
     * 格式化带有异常信息的日志消息
     *
     * @param level     日志级别
     * @param message   日志消息
     * @param throwable 异常信息
     * @param mdcData   MDC 数据
     * @param timestamp 时间戳
     * @param thread    线程名
     * @param logger    日志记录器名称
     * @return 格式化后的日志字符串
     */
    String format(Level level, String message, Throwable throwable, 
                  Map<String, String> mdcData, long timestamp, String thread, String logger);

    /**
     * 获取格式化器的类型
     *
     * @return 格式化器类型
     */
    String getType();

    /**
     * 设置格式化选项
     *
     * @param options 格式化选项
     */
    void setOptions(Map<String, String> options);
}
