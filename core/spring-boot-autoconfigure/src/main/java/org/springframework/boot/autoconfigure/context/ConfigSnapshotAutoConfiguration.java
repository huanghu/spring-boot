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

package org.springframework.boot.autoconfigure.context;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Auto-configuration for {@link ConfigSnapshotService}.
 *
 * @author Your Name
 * @since x.x.x
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(ConfigurationSnapshotProperties.class)
@ConditionalOnProperty(prefix = "spring.config-snapshot", name = "enabled", havingValue = "true")
public class ConfigSnapshotAutoConfiguration {

    @Bean
    public ConfigSnapshotService configSnapshotService(ConfigurationSnapshotProperties properties, 
                                                      Environment environment, 
                                                      ObjectMapper objectMapper) {
        return new ConfigSnapshotService(properties, environment, objectMapper);
    }

    @Bean
    public ConfigSnapshotApplicationListener configSnapshotApplicationListener(ConfigSnapshotService service) {
        return new ConfigSnapshotApplicationListener(service);
    }
}
