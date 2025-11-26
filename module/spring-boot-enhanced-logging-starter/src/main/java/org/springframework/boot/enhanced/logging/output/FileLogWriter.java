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
import org.springframework.util.StringUtils;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 文件日志输出器实现类
 * 将日志输出到文件
 *
 * @author <a href="mailto:huanghu@example.com">Huang Hu</a>
 * @since 1.0.0
 */
public class FileLogWriter implements LogOutputter {

    private static final String TYPE = "file";
    private static final String CONFIG_FILE_PATH = "filePath";
    private static final String CONFIG_FILE_ENCODING = "fileEncoding";
    private static final String CONFIG_BUFFER_SIZE = "bufferSize";
    private static final String CONFIG_AUTO_FLUSH = "autoFlush";
    private static final String CONFIG_MAX_FILE_SIZE = "maxFileSize";
    private static final String CONFIG_MAX_BACKUP_INDEX = "maxBackupIndex";

    private static final String DEFAULT_FILE_PATH = "logs/enhanced.log";
    private static final String DEFAULT_FILE_ENCODING = StandardCharsets.UTF_8.name();
    private static final int DEFAULT_BUFFER_SIZE = 8192;
    private static final boolean DEFAULT_AUTO_FLUSH = true;
    private static final long DEFAULT_MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB
    private static final int DEFAULT_MAX_BACKUP_INDEX = 5;

    private String filePath = DEFAULT_FILE_PATH;
    private String fileEncoding = DEFAULT_FILE_ENCODING;
    private int bufferSize = DEFAULT_BUFFER_SIZE;
    private boolean autoFlush = DEFAULT_AUTO_FLUSH;
    private long maxFileSize = DEFAULT_MAX_FILE_SIZE;
    private int maxBackupIndex = DEFAULT_MAX_BACKUP_INDEX;

    private BufferedWriter writer;
    private AtomicBoolean initialized = new AtomicBoolean(false);
    private AtomicLong currentFileSize = new AtomicLong(0);

    @Override
    public void initialize(OutputterConfig config) {
        if (initialized.get()) {
            return;
        }

        if (config != null) {
            if (StringUtils.hasText(config.getProperty(CONFIG_FILE_PATH))) {
                filePath = config.getProperty(CONFIG_FILE_PATH);
            }
            if (StringUtils.hasText(config.getProperty(CONFIG_FILE_ENCODING))) {
                fileEncoding = config.getProperty(CONFIG_FILE_ENCODING);
            }
            if (StringUtils.hasText(config.getProperty(CONFIG_BUFFER_SIZE))) {
                bufferSize = Integer.parseInt(config.getProperty(CONFIG_BUFFER_SIZE));
            }
            if (StringUtils.hasText(config.getProperty(CONFIG_AUTO_FLUSH))) {
                autoFlush = Boolean.parseBoolean(config.getProperty(CONFIG_AUTO_FLUSH));
            }
            if (StringUtils.hasText(config.getProperty(CONFIG_MAX_FILE_SIZE))) {
                maxFileSize = Long.parseLong(config.getProperty(CONFIG_MAX_FILE_SIZE));
            }
            if (StringUtils.hasText(config.getProperty(CONFIG_MAX_BACKUP_INDEX))) {
                maxBackupIndex = Integer.parseInt(config.getProperty(CONFIG_MAX_BACKUP_INDEX));
            }
        }

        try {
            // 创建父目录
            Path parentDir = Paths.get(filePath).getParent();
            if (parentDir != null) {
                Files.createDirectories(parentDir);
            }

            // 打开文件写入流
            File file = new File(filePath);
            if (file.exists()) {
                currentFileSize.set(file.length());
            }

            OutputStream outputStream = new FileOutputStream(file, true);
            OutputStreamWriter outputStreamWriter = new OutputStreamWriter(outputStream, fileEncoding);
            writer = new BufferedWriter(outputStreamWriter, bufferSize);

            initialized.set(true);
        } catch (IOException e) {
            System.err.println("Failed to initialize FileLogWriter: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void output(Level level, String message, String formattedMessage) {
        if (!isAvailable()) {
            return;
        }

        try {
            synchronized (this) {
                checkFileSize();
                writer.write(formattedMessage);
                writer.newLine();
                currentFileSize.addAndGet(formattedMessage.getBytes(fileEncoding).length + 1); // +1 for newline
                if (autoFlush) {
                    writer.flush();
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to write log to file: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void output(Level level, String message, String formattedMessage, Throwable throwable) {
        if (!isAvailable()) {
            return;
        }

        try {
            synchronized (this) {
                checkFileSize();
                writer.write(formattedMessage);
                writer.newLine();
                currentFileSize.addAndGet(formattedMessage.getBytes(fileEncoding).length + 1); // +1 for newline

                if (throwable != null) {
                    StringWriter sw = new StringWriter();
                    PrintWriter pw = new PrintWriter(sw);
                    throwable.printStackTrace(pw);
                    String stackTrace = sw.toString();
                    writer.write(stackTrace);
                    currentFileSize.addAndGet(stackTrace.getBytes(fileEncoding).length);
                }

                if (autoFlush) {
                    writer.flush();
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to write log to file: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 检查文件大小，如果超过限制则滚动日志文件
     */
    private void checkFileSize() throws IOException {
        if (currentFileSize.get() >= maxFileSize) {
            rollover();
        }
    }

    /**
     * 滚动日志文件
     */
    private void rollover() throws IOException {
        // 关闭当前文件
        close();

        // 重命名现有文件
        for (int i = maxBackupIndex - 1; i >= 1; i--) {
            File srcFile = new File(filePath + "." + i);
            File destFile = new File(filePath + "." + (i + 1));
            if (srcFile.exists()) {
                Files.move(srcFile.toPath(), destFile.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        }

        // 重命名当前文件为 .1
        File currentFile = new File(filePath);
        if (currentFile.exists()) {
            Files.move(currentFile.toPath(), new File(filePath + ".1").toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }

        // 重新打开新文件
        initialize(null);
    }

    @Override
    public boolean isAvailable() {
        return initialized.get() && writer != null;
    }

    @Override
    public void close() {
        if (initialized.getAndSet(false) && writer != null) {
            try {
                writer.flush();
                writer.close();
            } catch (IOException e) {
                System.err.println("Failed to close FileLogWriter: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    @Override
    public String getType() {
        return TYPE;
    }

    // Getters and Setters
    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getFileEncoding() {
        return fileEncoding;
    }

    public void setFileEncoding(String fileEncoding) {
        this.fileEncoding = fileEncoding;
    }

    public int getBufferSize() {
        return bufferSize;
    }

    public void setBufferSize(int bufferSize) {
        this.bufferSize = bufferSize;
    }

    public boolean isAutoFlush() {
        return autoFlush;
    }

    public void setAutoFlush(boolean autoFlush) {
        this.autoFlush = autoFlush;
    }

    public long getMaxFileSize() {
        return maxFileSize;
    }

    public void setMaxFileSize(long maxFileSize) {
        this.maxFileSize = maxFileSize;
    }

    public int getMaxBackupIndex() {
        return maxBackupIndex;
    }

    public void setMaxBackupIndex(int maxBackupIndex) {
        this.maxBackupIndex = maxBackupIndex;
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
        return "FileLogWriter{" +
               "type='" + TYPE + '\'' +
               ", filePath='" + filePath + '\'' +
               ", fileEncoding='" + fileEncoding + '\'' +
               ", bufferSize=" + bufferSize +
               ", autoFlush=" + autoFlush +
               ", maxFileSize=" + maxFileSize +
               ", maxBackupIndex=" + maxBackupIndex +
               ", initialized=" + initialized.get() +
               '}';
    }
}
