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

import java.io.PrintStream;
import java.util.HashMap;
import java.util.Map;

/**
 * 控制台日志输出器实现类
 * 将日志输出到控制台
 *
 * @author <a href="mailto:huanghu@example.com">Huang Hu</a>
 * @since 1.0.0
 */
public class ConsoleLogWriter implements LogOutputter {

    private static final String TYPE = "console";
    private static final String CONFIG_USE_SYSTEM_ERR = "useSystemErr";

    private PrintStream outputStream;
    private boolean useSystemErr = false;
    private boolean initialized = false;

    @Override
    public void initialize(OutputterConfig config) {
        if (config != null) {
            useSystemErr = Boolean.parseBoolean(config.getProperty(CONFIG_USE_SYSTEM_ERR, "false"));
        }

        outputStream = useSystemErr ? System.err : System.out;
        initialized = true;
    }

    @Override
    public void output(Level level, String message, String formattedMessage) {
        if (!isAvailable()) {
            return;
        }

        synchronized (outputStream) {
            outputStream.println(formattedMessage);
        }
    }

    @Override
    public void output(Level level, String message, String formattedMessage, Throwable throwable) {
        if (!isAvailable()) {
            return;
        }

        synchronized (outputStream) {
            outputStream.println(formattedMessage);
            if (throwable != null) {
                throwable.printStackTrace(outputStream);
            }
        }
    }

    @Override
    public boolean isAvailable() {
        return initialized && outputStream != null;
    }

    @Override
    public void close() {
        // 不关闭 System.out 或 System.err，因为它们由 JVM 管理
        initialized = false;
    }

    @Override
    public String getType() {
        return TYPE;
    }

    /**
     * 获取是否使用 System.err 输出
     *
     * @return 是否使用 System.err 输出
     */
    public boolean isUseSystemErr() {
        return useSystemErr;
    }

    /**
     * 设置是否使用 System.err 输出
     *
     * @param useSystemErr 是否使用 System.err 输出
     */
    public void setUseSystemErr(boolean useSystemErr) {
        this.useSystemErr = useSystemErr;
        if (initialized) {
            outputStream = useSystemErr ? System.err : System.out;
        }
    }

    /**
     * 创建默认配置
     *
     * @return 默认配置
     */
    public static OutputterConfig createDefaultConfig() {
        return new DefaultOutputterConfig();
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
        return "ConsoleLogWriter{" +
               "type='" + TYPE + '\'' +
               ", useSystemErr=" + useSystemErr +
               ", initialized=" + initialized +
               '}';
    }
}
