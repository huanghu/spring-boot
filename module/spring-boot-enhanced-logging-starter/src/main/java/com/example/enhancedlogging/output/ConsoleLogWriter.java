package com.example.enhancedlogging.output;

import com.example.enhancedlogging.config.EnhancedLoggingProperties;
import com.example.enhancedlogging.formatter.LogFormatter;
import org.slf4j.event.Level;
import org.springframework.stereotype.Component;

/**
 * Console Log Writer
 * Writes logs to the console output.
 *
 * @author Example
 */
@Component
public class ConsoleLogWriter implements LogWriter {

    private final EnhancedLoggingProperties.Output.Console consoleConfig;
    private final LogFormatter logFormatter;

    /**
     * Constructor with console configuration and log formatter.
     *
     * @param consoleConfig the console configuration
     * @param logFormatter the log formatter
     */
    public ConsoleLogWriter(EnhancedLoggingProperties.Output.Console consoleConfig, LogFormatter logFormatter) {
        this.consoleConfig = consoleConfig;
        this.logFormatter = logFormatter;
    }

    @Override
    public void write(Level level, String message, Throwable throwable, java.util.Map<String, String> mdcContext) {
        if (!consoleConfig.isEnabled()) {
            return;
        }

        String formattedMessage = logFormatter.format(level, message, throwable, mdcContext);

        // Write to appropriate stream based on log level
        if (level == Level.ERROR || level == Level.WARN) {
            System.err.print(formattedMessage);
        } else {
            System.out.print(formattedMessage);
        }
    }
}
