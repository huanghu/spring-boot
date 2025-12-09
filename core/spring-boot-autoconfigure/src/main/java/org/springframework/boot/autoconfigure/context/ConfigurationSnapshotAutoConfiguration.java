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

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.core.env.Environment;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Auto-configuration for configuration snapshot logging.
 *
 * @author Your Name
 * @since x.x.x
 */
@AutoConfiguration
@EnableConfigurationProperties(ConfigurationSnapshotProperties.class)
@ConditionalOnProperty(name = "spring.config-snapshot.enabled", havingValue = "true")
public class ConfigurationSnapshotAutoConfiguration {

    private final ConfigSnapshotService configSnapshotService;

    public ConfigurationSnapshotAutoConfiguration(ConfigurationSnapshotProperties properties, Environment environment, ObjectMapper objectMapper) {
        this.configSnapshotService = new ConfigSnapshotService(properties, environment, objectMapper);
    }

    public ApplicationListener<ContextRefreshedEvent> configurationSnapshotLogger() {
        return event -> configSnapshotService.logConfigurationSnapshot();
    }

}