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

import java.util.Map;

/**
 * 敏感字段脱敏处理接口
 * 定义了敏感字段脱敏的基本方法
 *
 * @author <a href="mailto:huanghu@example.com">Huang Hu</a>
 * @since 1.0.0
 */
public interface SensitiveFieldMasker {

    /**
     * 初始化脱敏配置
     *
     * @param sensitiveFields 敏感字段配置，key 为字段名，value 为脱敏规则
     */
    void initialize(Map<String, String> sensitiveFields);

    /**
     * 脱敏处理字符串
     *
     * @param input 原始字符串
     * @return 脱敏后的字符串
     */
    String mask(String input);

    /**
     * 脱敏处理 Map 中的敏感字段
     *
     * @param data 原始数据 Map
     * @return 脱敏后的数据 Map
     */
    Map<String, Object> mask(Map<String, Object> data);

    /**
     * 脱敏处理对象中的敏感字段
     *
     * @param object 原始对象
     * @return 脱敏后的对象
     */
    Object mask(Object object);

    /**
     * 添加自定义脱敏规则
     *
     * @param fieldName 字段名
     * @param maskRule  脱敏规则
     */
    void addMaskRule(String fieldName, String maskRule);

    /**
     * 移除脱敏规则
     *
     * @param fieldName 字段名
     */
    void removeMaskRule(String fieldName);

    /**
     * 获取所有脱敏规则
     *
     * @return 脱敏规则 Map
     */
    Map<String, String> getMaskRules();
}
