package org.springframework.boot.starter.enhancedlogging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 控制台日志输出器
 * <p>
 * 将日志输出到控制台
 * </p>
 *
 * @author Spring Boot Starter Developer
 * @since 1.0.0
 */
public class ConsoleLogWriter {

    private static final Logger logger = LoggerFactory.getLogger(ConsoleLogWriter.class);

    private final LogFormatter logFormatter;

    public ConsoleLogWriter(LogFormatter logFormatter) {
        this.logFormatter = logFormatter;
    }

    /**
     * 输出日志到控制台
     *
     * @param level     日志级别
     * @param message   日志消息
     * @param throwable 异常信息
     */
    public void write(String level, String message, Throwable throwable) {
        String formattedMessage = logFormatter.format(level, message, null, throwable);

        switch (level.toUpperCase()) {
            case "TRACE":
                logger.trace(formattedMessage);
                break;
            case "DEBUG":
                logger.debug(formattedMessage);
                break;
            case "INFO":
                logger.info(formattedMessage);
                break;
            case "WARN":
                logger.warn(formattedMessage);
                break;
            case "ERROR":
                logger.error(formattedMessage, throwable);
                break;
            default:
                logger.info(formattedMessage);
        }
    }

}
