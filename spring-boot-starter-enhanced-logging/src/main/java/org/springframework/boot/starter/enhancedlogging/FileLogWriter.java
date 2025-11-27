package org.springframework.boot.starter.enhancedlogging;

import org.springframework.boot.starter.enhancedlogging.EnhancedLoggingProperties.FileOutputProperties;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 文件日志输出器
 * <p>
 * 将日志输出到文件
 * </p>
 *
 * @author Spring Boot Starter Developer
 * @since 1.0.0
 */
public class FileLogWriter {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final ExecutorService executorService = Executors.newSingleThreadExecutor();

    private final FileOutputProperties fileOutputProperties;
    private final LogFormatter logFormatter;

    public FileLogWriter(FileOutputProperties fileOutputProperties, LogFormatter logFormatter) {
        this.fileOutputProperties = fileOutputProperties;
        this.logFormatter = logFormatter;
        // 确保日志目录存在
        ensureLogDirectoryExists();
    }

    /**
     * 输出日志到文件
     *
     * @param level     日志级别
     * @param message   日志消息
     * @param throwable 异常信息
     */
    public void write(String level, String message, Throwable throwable) {
        String formattedMessage = logFormatter.format(level, message, null, throwable);
        executorService.submit(() -> writeToFile(formattedMessage));
    }

    /**
     * 实际写入文件操作
     *
     * @param message 格式化后的日志消息
     */
    private void writeToFile(String message) {
        try {
            String logPath = getLogPath();
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(logPath, true))) {
                writer.write(message);
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 获取日志文件路径
     *
     * @return 日志文件路径
     */
    private String getLogPath() {
        String path = fileOutputProperties.getPath();
        if (path.contains("%d")) {
            LocalDateTime now = LocalDateTime.ofInstant(Instant.now(), ZoneId.systemDefault());
            String dateStr = DATE_FORMATTER.format(now);
            path = path.replace("%d", dateStr);
        }
        return path;
    }

    /**
     * 确保日志目录存在
     */
    private void ensureLogDirectoryExists() {
        String path = fileOutputProperties.getPath();
        int lastSeparatorIndex = path.lastIndexOf(File.separator);
        if (lastSeparatorIndex != -1) {
            String directoryPath = path.substring(0, lastSeparatorIndex);
            try {
                Files.createDirectories(Paths.get(directoryPath));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

}
