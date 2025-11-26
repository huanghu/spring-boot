package com.example.enhancedlogging.output;

import com.example.enhancedlogging.config.EnhancedLoggingProperties;
import com.example.enhancedlogging.formatter.LogFormatter;
import org.slf4j.event.Level;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.Map;

/**
 * File Log Writer
 * Writes logs to files with rotation support.
 *
 * @author Example
 */
@Component
public class FileLogWriter implements LogWriter {

    private final EnhancedLoggingProperties.Output.File fileConfig;
    private final LogFormatter logFormatter;

    /**
     * Constructor with file configuration and log formatter.
     *
     * @param fileConfig the file configuration
     * @param logFormatter the log formatter
     */
    public FileLogWriter(EnhancedLoggingProperties.Output.File fileConfig, LogFormatter logFormatter) {
        this.fileConfig = fileConfig;
        this.logFormatter = logFormatter;
    }

    @Override
    public void write(Level level, String message, Throwable throwable, Map<String, String> mdcContext) {
        if (!fileConfig.isEnabled()) {
            return;
        }

        try {
            String formattedMessage = logFormatter.format(level, message, throwable, mdcContext);

            // Ensure directory exists
            Files.createDirectories(Paths.get(fileConfig.getPath()).getParent());

            // Write to file
            Files.write(
                    Paths.get(fileConfig.getPath()),
                    formattedMessage.getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND
            );

            // Check file size and rotate if necessary (simplified for this example)
            checkAndRotateFile();
        } catch (IOException e) {
            // Handle file write error
            System.err.println("Failed to write log to file: " + e.getMessage());
        }
    }

    /**
     * Checks if the log file needs rotation and rotates it if necessary.
     */
    private void checkAndRotateFile() throws IOException {
        // Simplified rotation logic - in a real implementation, this would be more robust
        java.nio.file.Path filePath = Paths.get(fileConfig.getPath());
        if (Files.exists(filePath)) {
            long fileSize = Files.size(filePath);
            long maxFileSize = fileConfig.getMaxFileSize() * 1024 * 1024; // Convert MB to bytes

            if (fileSize >= maxFileSize) {
                // Rotate file
                Files.move(
                        filePath,
                        Paths.get(fileConfig.getPath() + "." + System.currentTimeMillis()),
                        StandardCopyOption.REPLACE_EXISTING
                );

                // Clean up old files
                cleanupOldFiles();
            }
        }
    }

    /**
     * Cleans up old log files based on max history.
     */
    private void cleanupOldFiles() throws IOException {
        // Simplified cleanup logic - in a real implementation, this would be more robust
        java.nio.file.Path parentDir = Paths.get(fileConfig.getPath()).getParent();
        if (Files.exists(parentDir)) {
            // This would need to be implemented with actual file listing and sorting
        }
    }
}
