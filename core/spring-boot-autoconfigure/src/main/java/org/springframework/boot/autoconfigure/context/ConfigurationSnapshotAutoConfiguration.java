/*
 * Copyright 2012-2024 the original author or authors.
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
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.ContextRefreshedEvent;

/**
 * Auto-configuration for the configuration snapshot feature.
 *
 * @author Your Name
 * @since 3.3.0
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(prefix = "spring.config-snapshot", name = "enabled", havingValue = "true")
@EnableConfigurationProperties(ConfigurationSnapshotProperties.class)
public class ConfigurationSnapshotAutoConfiguration {

    @Bean
    public ConfigurationSnapshotService configurationSnapshotService(
            ConfigurationSnapshotProperties properties,
            org.springframework.core.env.Environment environment) {
        return new ConfigurationSnapshotService(properties, environment);
    }

    @Bean
    public ApplicationListener<ContextRefreshedEvent> configurationSnapshotApplicationListener(
            ConfigurationSnapshotService service) {
        return event -> service.logConfigurationSnapshot();
    }

}
