package com.example.enhancedlogging.masker;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 默认敏感字段脱敏处理器实现
 * 提供常见敏感字段的脱敏处理
 * 
 * @author Spring Boot Enhanced Logging Team
 * @version 1.0.0
 */
public class DefaultSensitiveFieldMasker implements SensitiveFieldMasker {
    
    private static final String DEFAULT_MASK_PATTERN = "***";
    private final Set<String> sensitiveFields;
    private final String maskPattern;
    
    // 预定义的正则表达式模式
    private static final Pattern EMAIL_PATTERN = Pattern.compile("([a-zA-Z0-9._%+-]+)@([a-zA-Z0-9.-]+\\.[a-zA-Z]{2,})");
    private static final Pattern PHONE_PATTERN = Pattern.compile("(\\d{3})\\d{4}(\\d{4})");
    private static final Pattern IDCARD_PATTERN = Pattern.compile("(\\d{6})\\d{8}(\\d{4})");
    private static final Pattern BANKCARD_PATTERN = Pattern.compile("(\\d{4})\\d{8,12}(\\d{4})");
    
    public DefaultSensitiveFieldMasker() {
        this.sensitiveFields = new HashSet<>();
        this.maskPattern = DEFAULT_MASK_PATTERN;
        initializeDefaultSensitiveFields();
    }
    
    public DefaultSensitiveFieldMasker(Set<String> sensitiveFields, String maskPattern) {
        this.sensitiveFields = new HashSet<>(sensitiveFields);
        this.maskPattern = maskPattern != null ? maskPattern : DEFAULT_MASK_PATTERN;
        initializeDefaultSensitiveFields();
    }
    
    /**
     * 初始化默认敏感字段
     */
    private void initializeDefaultSensitiveFields() {
        sensitiveFields.add("password");
        sensitiveFields.add("pwd");
        sensitiveFields.add("pass");
        sensitiveFields.add("idCard");
        sensitiveFields.add("idcard");
        sensitiveFields.add("id");
        sensitiveFields.add("phone");
        sensitiveFields.add("mobile");
        sensitiveFields.add("tel");
        sensitiveFields.add("email");
        sensitiveFields.add("mail");
        sensitiveFields.add("bankCard");
        sensitiveFields.add("bankcard");
        sensitiveFields.add("cardNo");
        sensitiveFields.add("cardno");
        sensitiveFields.add("secret");
        sensitiveFields.add("token");
        sensitiveFields.add("key");
        sensitiveFields.add("apiKey");
        sensitiveFields.add("apikey");
    }
    
    @Override
    public String mask(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        
        // 对文本进行通用的脱敏处理
        String maskedText = text;
        
        // 邮箱脱敏
        maskedText = EMAIL_PATTERN.matcher(maskedText).replaceAll("$1***@$2");
        
        // 手机号脱敏
        maskedText = PHONE_PATTERN.matcher(maskedText).replaceAll("$1****$2");
        
        // 身份证号脱敏
        maskedText = IDCARD_PATTERN.matcher(maskedText).replaceAll("$1********$2");
        
        // 银行卡号脱敏
        maskedText = BANKCARD_PATTERN.matcher(maskedText).replaceAll("$1************$2");
        
        return maskedText;
    }
    
    @Override
    public String maskField(String fieldName, String fieldValue) {
        if (fieldName == null || fieldValue == null) {
            return fieldValue;
        }
        
        String lowerFieldName = fieldName.toLowerCase();
        
        // 根据字段类型进行特定的脱敏处理
        if (lowerFieldName.contains("password") || lowerFieldName.contains("pwd") || lowerFieldName.contains("pass")) {
            return maskPattern;
        }
        
        if (lowerFieldName.contains("phone") || lowerFieldName.contains("mobile") || lowerFieldName.contains("tel")) {
            return maskPhone(fieldValue);
        }
        
        if (lowerFieldName.contains("email") || lowerFieldName.contains("mail")) {
            return maskEmail(fieldValue);
        }
        
        if (lowerFieldName.contains("idcard") || lowerFieldName.contains("id")) {
            return maskIdCard(fieldValue);
        }
        
        if (lowerFieldName.contains("bankcard") || lowerFieldName.contains("cardno")) {
            return maskBankCard(fieldValue);
        }
        
        if (lowerFieldName.contains("token") || lowerFieldName.contains("secret") || lowerFieldName.contains("key")) {
            return maskPattern;
        }
        
        // 通用脱敏处理
        return mask(fieldValue);
    }
    
    @Override
    public boolean supports(String fieldName) {
        if (fieldName == null) {
            return false;
        }
        
        String lowerFieldName = fieldName.toLowerCase();
        return sensitiveFields.stream().anyMatch(field -> lowerFieldName.contains(field.toLowerCase()));
    }
    
    @Override
    public String getName() {
        return "DefaultSensitiveFieldMasker";
    }
    
    /**
     * 手机号脱敏
     * 
     * @param phone 手机号
     * @return 脱敏后的手机号
     */
    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) {
            return maskPattern;
        }
        
        StringBuilder masked = new StringBuilder();
        masked.append(phone.substring(0, 3));
        masked.append("****");
        masked.append(phone.substring(phone.length() - 4));
        
        return masked.toString();
    }
    
    /**
     * 邮箱脱敏
     * 
     * @param email 邮箱地址
     * @return 脱敏后的邮箱地址
     */
    private String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return maskPattern;
        }
        
        String[] parts = email.split("@");
        if (parts[0].length() <= 3) {
            return maskPattern + "@" + parts[1];
        }
        
        StringBuilder masked = new StringBuilder();
        masked.append(parts[0].substring(0, 3));
        masked.append("***@");
        masked.append(parts[1]);
        
        return masked.toString();
    }
    
    /**
     * 身份证号脱敏
     * 
     * @param idCard 身份证号
     * @return 脱敏后的身份证号
     */
    private String maskIdCard(String idCard) {
        if (idCard == null || idCard.length() < 10) {
            return maskPattern;
        }
        
        StringBuilder masked = new StringBuilder();
        masked.append(idCard.substring(0, 6));
        masked.append("********");
        masked.append(idCard.substring(idCard.length() - 4));
        
        return masked.toString();
    }
    
    /**
     * 银行卡号脱敏
     * 
     * @param bankCard 银行卡号
     * @return 脱敏后的银行卡号
     */
    private String maskBankCard(String bankCard) {
        if (bankCard == null || bankCard.length() < 12) {
            return maskPattern;
        }
        
        StringBuilder masked = new StringBuilder();
        masked.append(bankCard.substring(0, 4));
        masked.append("************");
        masked.append(bankCard.substring(bankCard.length() - 4));
        
        return masked.toString();
    }
}