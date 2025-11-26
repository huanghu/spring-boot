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

/**
 * 日志输出目标枚举
 * 定义了日志可以输出的不同目标
 *
 * @author <a href="mailto:huanghu@example.com">Huang Hu</a>
 * @since 1.0.0
 */
public enum LoggingOutputTarget {

    /**
     * 控制台输出
     */
    CONSOLE("console"),

    /**
     * 文件输出
     */
    FILE("file"),

    /**
     * HTTP 推送输出
     */
    HTTP("http");

    private final String value;

    /**
     * 构造函数
     *
     * @param value 枚举值的字符串表示
     */
    LoggingOutputTarget(String value) {
        this.value = value;
    }

    /**
     * 获取枚举值的字符串表示
     *
     * @return 枚举值的字符串表示
     */
    public String getValue() {
        return value;
    }

    /**
     * 根据字符串值获取枚举实例
     *
     * @param value 字符串值
     * @return 对应的枚举实例
     * @throws IllegalArgumentException 如果没有找到对应的枚举实例
     */
    public static LoggingOutputTarget fromValue(String value) {
        for (LoggingOutputTarget target : LoggingOutputTarget.values()) {
            if (target.value.equalsIgnoreCase(value)) {
                return target;
            }
        }
        throw new IllegalArgumentException("Invalid LoggingOutputTarget value: " + value);
    }

    /**
     * 获取所有枚举值的字符串表示
     *
     * @return 所有枚举值的字符串表示集合
     */
    public static Set<String> getAllValues() {
        Set<String> values = new HashSet<>();
        for (LoggingOutputTarget target : LoggingOutputTarget.values()) {
            values.add(target.value);
        }
        return values;
    }
}
