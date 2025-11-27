package org.springframework.boot.starter.enhancedlogging;

import org.springframework.boot.starter.enhancedlogging.EnhancedLoggingProperties.SensitiveProperties;

import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 默认敏感字段脱敏处理器实现
 * <p>
 * 对常见敏感字段进行脱敏处理，支持配置自定义脱敏字段和正则表达式
 * </p>
 *
 * @author Spring Boot Starter Developer
 * @since 1.0.0
 */
public class DefaultSensitiveFieldMasker implements SensitiveFieldMasker {

    private static final String DEFAULT_MASK = "***";
    private static final String PASSWORD_MASK = "******";

    private final SensitiveProperties sensitiveProperties;

    public DefaultSensitiveFieldMasker(SensitiveProperties sensitiveProperties) {
        this.sensitiveProperties = sensitiveProperties;
    }

    @Override
    public String maskSensitiveFields(String message) {
        if (message == null || message.isEmpty()) {
            return message;
        }

        String maskedMessage = message;

        // 处理默认敏感字段
        maskedMessage = maskPassword(maskedMessage);
        maskedMessage = maskIdCard(maskedMessage);
        maskedMessage = maskPhone(maskedMessage);
        maskedMessage = maskEmail(maskedMessage);

        // 处理配置的敏感字段
        List<String> sensitiveFields = sensitiveProperties.getFields();
        if (sensitiveFields != null && !sensitiveFields.isEmpty()) {
            for (String field : sensitiveFields) {
                maskedMessage = maskField(maskedMessage, field);
            }
        }

        // 处理配置的正则表达式
        Map<String, String> patterns = sensitiveProperties.getPatterns();
        if (patterns != null && !patterns.isEmpty()) {
            for (Map.Entry<String, String> entry : patterns.entrySet()) {
                maskedMessage = maskByPattern(maskedMessage, entry.getKey(), entry.getValue());
            }
        }

        return maskedMessage;
    }

    /**
     * 脱敏密码字段
     *
     * @param message 原始消息
     * @return 脱敏后的消息
     */
    private String maskPassword(String message) {
        return maskField(message, "password");
    }

    /**
     * 脱敏身份证号码
     *
     * @param message 原始消息
     * @return 脱敏后的消息
     */
    private String maskIdCard(String message) {
        Pattern pattern = Pattern.compile("(\d{6})(\d{8})(\d{4})");
        Matcher matcher = pattern.matcher(message);
        if (matcher.find()) {
            return matcher.replaceAll("$1********$3");
        }
        return message;
    }

    /**
     * 脱敏手机号码
     *
     * @param message 原始消息
     * @return 脱敏后的消息
     */
    private String maskPhone(String message) {
        Pattern pattern = Pattern.compile("(\d{3})(\d{4})(\d{4})");
        Matcher matcher = pattern.matcher(message);
        if (matcher.find()) {
            return matcher.replaceAll("$1****$3");
        }
        return message;
    }

    /**
     * 脱敏电子邮件
     *
     * @param message 原始消息
     * @return 脱敏后的消息
     */
    private String maskEmail(String message) {
        Pattern pattern = Pattern.compile("(\w{1,3})(\w+)(@\w+\.\w+)");
        Matcher matcher = pattern.matcher(message);
        if (matcher.find()) {
            return matcher.replaceAll("$1****$3");
        }
        return message;
    }

    /**
     * 脱敏指定字段
     *
     * @param message 原始消息
     * @param field   敏感字段名
     * @return 脱敏后的消息
     */
    private String maskField(String message, String field) {
        String regex = String.format("(%s\\s*[:=]\\s*)([^,;}\s]+)", field);
        Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(message);
        if (matcher.find()) {
            String mask = "password".equalsIgnoreCase(field) ? PASSWORD_MASK : DEFAULT_MASK;
            return matcher.replaceAll("$1" + mask);
        }
        return message;
    }

    /**
     * 根据正则表达式脱敏
     *
     * @param message 原始消息
     * @param regex   正则表达式
     * @param mask    脱敏掩码
     * @return 脱敏后的消息
     */
    private String maskByPattern(String message, String regex, String mask) {
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(message);
        return matcher.replaceAll(mask != null && !mask.isEmpty() ? mask : DEFAULT_MASK);
    }

}
