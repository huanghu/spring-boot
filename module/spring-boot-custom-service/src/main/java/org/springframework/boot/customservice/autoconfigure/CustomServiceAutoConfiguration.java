/*
 * Copyright 2012-present the original author or authors.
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

package org.springframework.boot.customservice.autoconfigure;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.customservice.core.CustomServiceClient;

/**
 * {@link EnableAutoConfiguration Auto-configuration} for the custom service.
 *
 * @author Your Name
 * @since 1.0.0
 */
@AutoConfiguration
@ConditionalOnClass(CustomServiceClient.class)
@EnableConfigurationProperties(CustomServiceProperties.class)
@ConditionalOnProperty(prefix = "spring.custom-service", name = "enabled", havingValue = "true", matchIfMissing = true)
public class CustomServiceAutoConfiguration {

    private final CustomServiceProperties properties;

    /**
     * Creates a new {@link CustomServiceAutoConfiguration} with the given properties.
     *
     * @param properties the custom service properties
     */
    public CustomServiceAutoConfiguration(CustomServiceProperties properties) {
        this.properties = properties;
    }

    /**
     * Creates a {@link CustomServiceClient} bean if one is not already present.
     *
     * @return the custom service client
     */
    @Bean
    @ConditionalOnMissingBean
    public CustomServiceClient customServiceClient() {
        return new CustomServiceClient(
                this.properties.getApiKey(),
                this.properties.getBaseUrl(),
                this.properties.getTimeout()
        );
    }
}
