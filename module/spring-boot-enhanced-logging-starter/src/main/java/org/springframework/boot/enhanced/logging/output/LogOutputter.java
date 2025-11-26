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

/**
 * 日志输出器接口
 * 定义了日志输出的基本方法
 *
 * @author <a href="mailto:huanghu@example.com">Huang Hu</a>
 * @since 1.0.0
 */
public interface LogOutputter {

    /**
     * 初始化输出器
     *
     * @param config 输出器配置
     */
    void initialize(OutputterConfig config);

    /**
     * 输出日志
     *
     * @param level     日志级别
     * @param message   日志消息
     * @param formattedMessage 格式化后的日志消息
     */
    void output(Level level, String message, String formattedMessage);

    /**
     * 输出带有异常信息的日志
     *
     * @param level     日志级别
     * @param message   日志消息
     * @param formattedMessage 格式化后的日志消息
     * @param throwable 异常信息
     */
    void output(Level level, String message, String formattedMessage, Throwable throwable);

    /**
     * 检查输出器是否可用
     *
     * @return 输出器是否可用
     */
    boolean isAvailable();

    /**
     * 关闭输出器
     */
    void close();

    /**
     * 获取输出器类型
     *
     * @return 输出器类型
     */
    String getType();

    /**
     * 输出器配置接口
     */
    interface OutputterConfig {

        /**
         * 获取配置属性
         *
         * @param key 属性键
         * @return 属性值
         */
        String getProperty(String key);

        /**
         * 获取配置属性，带有默认值
         *
         * @param key          属性键
         * @param defaultValue 默认值
         * @return 属性值
         */
        String getProperty(String key, String defaultValue);

        /**
         * 设置配置属性
         *
         * @param key   属性键
         * @param value 属性值
         */
        void setProperty(String key, String value);
    }
}
