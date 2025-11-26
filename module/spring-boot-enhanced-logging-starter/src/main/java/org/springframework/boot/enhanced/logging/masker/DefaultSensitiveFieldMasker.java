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

package org.springframework.boot.enhanced.logging.masker;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.util.StringUtils;

import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * 默认敏感字段脱敏处理实现类
 * 提供基于正则表达式的敏感字段脱敏功能
 *
 * @author <a href="mailto:huanghu@example.com">Huang Hu</a>
 * @since 1.0.0
 */
public class DefaultSensitiveFieldMasker implements SensitiveFieldMasker {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final String DEFAULT_MASK = "***";

    private final Map<String, Pattern> fieldPatterns = new ConcurrentHashMap<>();
    private final Map<String, String> replacementPatterns = new ConcurrentHashMap<>();

    @Override
    public void initialize(Map<String, String> sensitiveFields) {
        if (sensitiveFields == null || sensitiveFields.isEmpty()) {
            return;
        }

        for (Map.Entry<String, String> entry : sensitiveFields.entrySet()) {
            String fieldName = entry.getKey();
            String maskRule = entry.getValue();

            // 检查是否是正则表达式替换规则（包含分组和替换）
            if (maskRule.contains("$1") || maskRule.contains("\\1")) {
                // 规则格式: 正则表达式$替换模板
                int separatorIndex = maskRule.lastIndexOf('$');
                if (separatorIndex > 0) {
                    String regex = maskRule.substring(0, separatorIndex);
                    String replacement = maskRule.substring(separatorIndex);
                    fieldPatterns.put(fieldName, Pattern.compile(regex));
                    replacementPatterns.put(fieldName, replacement);
                } else {
                    // 如果没有分隔符，视为简单替换
                    fieldPatterns.put(fieldName, Pattern.compile(fieldName + "\\s*=\\s*\\\"?([^\\\"\\s]+)\\\"?"));
                    replacementPatterns.put(fieldName, fieldName + "=$1" + DEFAULT_MASK);
                }
            } else {
                // 简单替换，使用默认的字段匹配模式
                fieldPatterns.put(fieldName, Pattern.compile(fieldName + "\\s*=\\s*\\\"?([^\\\"\\s]+)\\\"?"));
                replacementPatterns.put(fieldName, fieldName + "=" + maskRule);
            }
        }
    }

    @Override
    public String mask(String input) {
        if (!StringUtils.hasText(input) || fieldPatterns.isEmpty()) {
            return input;
        }

        String masked = input;
        for (Map.Entry<String, Pattern> entry : fieldPatterns.entrySet()) {
            String fieldName = entry.getKey();
            Pattern pattern = entry.getValue();
            String replacement = replacementPatterns.getOrDefault(fieldName, DEFAULT_MASK);
            masked = pattern.matcher(masked).replaceAll(replacement);
        }
        return masked;
    }

    @Override
    public Map<String, Object> mask(Map<String, Object> data) {
        if (data == null || data.isEmpty() || fieldPatterns.isEmpty()) {
            return data;
        }

        Map<String, Object> maskedData = new HashMap<>();
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();

            if (fieldPatterns.containsKey(key) && value != null) {
                String stringValue = value.toString();
                Pattern pattern = fieldPatterns.get(key);
                String replacement = replacementPatterns.getOrDefault(key, DEFAULT_MASK);
                maskedData.put(key, pattern.matcher(stringValue).replaceAll(replacement));
            } else if (value instanceof Map) {
                maskedData.put(key, mask((Map<String, Object>) value));
            } else if (value instanceof List) {
                maskedData.put(key, mask((List<?>) value));
            } else {
                maskedData.put(key, value);
            }
        }
        return maskedData;
    }

    @Override
    public Object mask(Object object) {
        if (object == null || fieldPatterns.isEmpty()) {
            return object;
        }

        // 如果是简单类型，直接返回
        if (object instanceof String || object instanceof Number || object instanceof Boolean) {
            return object;
        }

        // 如果是集合类型，递归处理
        if (object instanceof Map) {
            return mask((Map<String, Object>) object);
        }
        if (object instanceof List) {
            return mask((List<?>) object);
        }

        // 处理自定义对象
        try {
            Map<String, Object> objectMap = OBJECT_MAPPER.convertValue(object, Map.class);
            Map<String, Object> maskedMap = mask(objectMap);
            return OBJECT_MAPPER.convertValue(maskedMap, object.getClass());
        } catch (Exception e) {
            // 如果转换失败，尝试使用反射处理
            return maskUsingReflection(object);
        }
    }

    /**
     * 使用反射处理对象脱敏
     *
     * @param object 原始对象
     * @return 脱敏后的对象
     */
    private Object maskUsingReflection(Object object) {
        try {
            Object maskedObject = object.getClass().newInstance();
            Field[] fields = object.getClass().getDeclaredFields();

            for (Field field : fields) {
                field.setAccessible(true);
                String fieldName = field.getName();
                Object value = field.get(object);

                if (fieldPatterns.containsKey(fieldName) && value != null) {
                    String stringValue = value.toString();
                    Pattern pattern = fieldPatterns.get(fieldName);
                    String replacement = replacementPatterns.getOrDefault(fieldName, DEFAULT_MASK);
                    String maskedValue = pattern.matcher(stringValue).replaceAll(replacement);
                    field.set(maskedObject, convertToFieldType(maskedValue, field.getType()));
                } else if (value instanceof Map) {
                    field.set(maskedObject, mask((Map<String, Object>) value));
                } else if (value instanceof List) {
                    field.set(maskedObject, mask((List<?>) value));
                } else {
                    field.set(maskedObject, value);
                }
            }

            return maskedObject;
        } catch (Exception e) {
            // 如果反射处理也失败，返回原始对象
            return object;
        }
    }

    /**
     * 将字符串转换为指定类型
     *
     * @param value 字符串值
     * @param type  目标类型
     * @return 转换后的值
     */
    private Object convertToFieldType(String value, Class<?> type) {
        if (String.class.equals(type)) {
            return value;
        } else if (Integer.class.equals(type) || int.class.equals(type)) {
            try { return Integer.parseInt(value); }
            catch (NumberFormatException e) { return 0; }
        } else if (Long.class.equals(type) || long.class.equals(type)) {
            try { return Long.parseLong(value); }
            catch (NumberFormatException e) { return 0L; }
        } else if (Double.class.equals(type) || double.class.equals(type)) {
            try { return Double.parseDouble(value); }
            catch (NumberFormatException e) { return 0.0; }
        } else if (Boolean.class.equals(type) || boolean.class.equals(type)) {
            return Boolean.parseBoolean(value);
        }
        return value;
    }

    /**
     * 处理列表类型的脱敏
     *
     * @param list 原始列表
     * @return 脱敏后的列表
     */
    private List<?> mask(List<?> list) {
        if (list == null || list.isEmpty()) {
            return list;
        }

        List<Object> maskedList = new ArrayList<>();
        for (Object item : list) {
            maskedList.add(mask(item));
        }
        return maskedList;
    }

    @Override
    public void addMaskRule(String fieldName, String maskRule) {
        if (!StringUtils.hasText(fieldName) || !StringUtils.hasText(maskRule)) {
            return;
        }

        if (maskRule.contains("$1") || maskRule.contains("\\1")) {
            int separatorIndex = maskRule.lastIndexOf('$');
            if (separatorIndex > 0) {
                String regex = maskRule.substring(0, separatorIndex);
                String replacement = maskRule.substring(separatorIndex);
                fieldPatterns.put(fieldName, Pattern.compile(regex));
                replacementPatterns.put(fieldName, replacement);
            } else {
                fieldPatterns.put(fieldName, Pattern.compile(fieldName + "\\s*=\\s*\\\"?([^\\\"\\s]+)\\\"?"));
                replacementPatterns.put(fieldName, fieldName + "=$1" + DEFAULT_MASK);
            }
        } else {
            fieldPatterns.put(fieldName, Pattern.compile(fieldName + "\\s*=\\s*\\\"?([^\\\"\\s]+)\\\"?"));
            replacementPatterns.put(fieldName, fieldName + "=" + maskRule);
        }
    }

    @Override
    public void removeMaskRule(String fieldName) {
        if (!StringUtils.hasText(fieldName)) {
            return;
        }

        fieldPatterns.remove(fieldName);
        replacementPatterns.remove(fieldName);
    }

    @Override
    public Map<String, String> getMaskRules() {
        Map<String, String> rules = new HashMap<>();
        for (Map.Entry<String, Pattern> entry : fieldPatterns.entrySet()) {
            String fieldName = entry.getKey();
            Pattern pattern = entry.getValue();
            String replacement = replacementPatterns.getOrDefault(fieldName, DEFAULT_MASK);
            rules.put(fieldName, pattern.pattern() + replacement);
        }
        return rules;
    }

    @Override
    public String toString() {
        return "DefaultSensitiveFieldMasker{" +
               "fieldPatterns=" + fieldPatterns +
               ", replacementPatterns=" + replacementPatterns +
               '}';
    }
}
