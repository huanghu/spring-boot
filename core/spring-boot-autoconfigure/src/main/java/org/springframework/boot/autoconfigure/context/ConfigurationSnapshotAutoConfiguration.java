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

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ApplicationReadyEvent;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;

/**
 * {@link EnableAutoConfiguration Auto-configuration} for the configuration snapshot
 * feature. Automatically prints a snapshot of the current configuration when the
 * application is ready.
 *
 * @author Your Name
 * @since x.x.x
 */
@AutoConfiguration
@EnableConfigurationProperties(ConfigurationSnapshotProperties.class)
@ConditionalOnProperty(prefix = "spring.config-snapshot", name = "enabled", havingValue = "true")
public class ConfigurationSnapshotAutoConfiguration {

    private final ConfigurationSnapshotProperties properties;

    private final Environment environment;

    private final ObjectMapper objectMapper;

    public ConfigurationSnapshotAutoConfiguration(ConfigurationSnapshotProperties properties, Environment environment) {
        this.properties = properties;
        this.environment = environment;
        this.objectMapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    }

    @Bean
    public ApplicationListener<ApplicationReadyEvent> configurationSnapshotListener() {
        return new ApplicationListener<ApplicationReadyEvent>() {
            @Override
            public void onApplicationEvent(ApplicationReadyEvent event) {
                try {
                    String snapshot = createConfigurationSnapshot();
                    if (properties.getLogTo() == ConfigurationSnapshotProperties.LogTo.CONSOLE) {
                        System.out.println("Configuration Snapshot:");
                        System.out.println(snapshot);
                    } else if (properties.getLogTo() == ConfigurationSnapshotProperties.LogTo.FILE) {
                        writeSnapshotToFile(snapshot);
                    }
                } catch (JsonProcessingException e) {
                    System.err.println("Failed to create configuration snapshot: " + e.getMessage());
                } catch (IOException e) {
                    System.err.println("Failed to write configuration snapshot to file: " + e.getMessage());
                }
            }
        };
    }

    private String createConfigurationSnapshot() throws JsonProcessingException {
        Map<String, Object> snapshot = new HashMap<>();

        // Add active profiles
        String[] activeProfiles = environment.getActiveProfiles();
        snapshot.put("activeProfiles", activeProfiles);

        // Add included properties
        Map<String, Object> propertiesMap = new HashMap<>();
        if (properties.getInclude() != null && !properties.getInclude().isEmpty()) {
            for (String propertyKey : properties.getInclude()) {
                String propertyValue = environment.getProperty(propertyKey);
                if (StringUtils.hasText(propertyValue)) {
                    propertiesMap.put(propertyKey, propertyValue);
                }
            }
        }
        snapshot.put("properties", propertiesMap);

        // Convert to JSON
        return objectMapper.writeValueAsString(snapshot);
    }

    private void writeSnapshotToFile(String snapshot) throws IOException {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String filename = "config-snapshot-" + timestamp + ".log";
        try (FileWriter writer = new FileWriter(filename)) {
            writer.write(snapshot);
        }
        System.out.println("Configuration snapshot written to file: " + filename);
    }

}
