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

package org.springframework.boot.enhanced.logging.mdc;

import java.util.Map;

/**
 * MDC（Mapped Diagnostic Context）注入器接口
 * 定义了 MDC 数据的注入和清理方法
 *
 * @author <a href="mailto:huanghu@example.com">Huang Hu</a>
 * @since 1.0.0
 */
public interface MdcInjector {

    /**
     * 初始化 MDC 配置
     *
     * @param defaultFields  默认注入的字段
     * @param customFields   自定义注入的字段
     */
    void initialize(Set<String> defaultFields, Map<String, String> customFields);

    /**
     * 注入默认 MDC 字段
     */
    void injectDefaultFields();

    /**
     * 注入自定义 MDC 字段
     */
    void injectCustomFields();

    /**
     * 注入所有 MDC 字段（默认字段 + 自定义字段）
     */
    void injectAllFields();

    /**
     * 注入指定的 MDC 字段
     *
     * @param fieldName  字段名
     * @param fieldValue 字段值
     */
    void injectField(String fieldName, String fieldValue);

    /**
     * 注入多个 MDC 字段
     *
     * @param fields 字段 Map
     */
    void injectFields(Map<String, String> fields);

    /**
     * 清理指定的 MDC 字段
     *
     * @param fieldName 字段名
     */
    void clearField(String fieldName);

    /**
     * 清理所有 MDC 字段
     */
    void clearAllFields();

    /**
     * 获取当前 MDC 中的所有字段
     *
     * @return 当前 MDC 字段 Map
     */
    Map<String, String> getCurrentMdc();

    /**
     * 添加自定义 MDC 字段
     *
     * @param fieldName  字段名
     * @param fieldValue 字段值
     */
    void addCustomField(String fieldName, String fieldValue);

    /**
     * 移除自定义 MDC 字段
     *
     * @param fieldName 字段名
     */
    void removeCustomField(String fieldName);

    /**
     * 获取所有自定义 MDC 字段
     *
     * @return 自定义 MDC 字段 Map
     */
    Map<String, String> getCustomFields();
}
