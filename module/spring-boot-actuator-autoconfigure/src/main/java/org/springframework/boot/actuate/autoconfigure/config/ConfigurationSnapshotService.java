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

package org.springframework.boot.actuate.autoconfigure.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.PropertySource;
import org.springframework.util.StringUtils;

import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service responsible for generating and logging configuration snapshots.
 *
 * @author [Your Name]
 * @since [Project Version]
 */
public class ConfigurationSnapshotService {

    private final ConfigurableEnvironment environment;
    private final ConfigurationSnapshotProperties properties;
    private final ObjectMapper objectMapper;

    public ConfigurationSnapshotService(ConfigurableEnvironment environment,
                                          ConfigurationSnapshotProperties properties,
                                          ObjectMapper objectMapper) {
        this.environment = environment;
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    /**
     * Generate and log the configuration snapshot.
     */
    public void generateSnapshot() {
        // Create snapshot data
        Map<String, Object> snapshot = new HashMap<>();
        snapshot.put("activeProfiles", environment.getActiveProfiles());

        // Add included properties
        Map<String, Object> includedProperties = new HashMap<>();
        if (properties.getInclude() != null && !properties.getInclude().isEmpty()) {
            for (String key : properties.getInclude()) {
                String value = environment.getProperty(key);
                if (value != null) {
                    includedProperties.put(key, value);
                }
            }
        }
        snapshot.put("properties", includedProperties);

        try {
            // Convert to JSON
            String jsonSnapshot = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(snapshot);

            // Log to specified location
            if (properties.getLogTo() == ConfigurationSnapshotProperties.LogTo.CONSOLE) {
                System.out.println("Configuration Snapshot:");
                System.out.println(jsonSnapshot);
            } else if (properties.getLogTo() == ConfigurationSnapshotProperties.LogTo.FILE) {
                String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
                String filename = "config-snapshot-" + timestamp + ".log";
                try (FileWriter writer = new FileWriter(filename)) {
                    writer.write(jsonSnapshot);
                }
                System.out.println("Configuration Snapshot written to file: " + filename);
            }
        } catch (IOException e) {
            System.err.println("Failed to generate configuration snapshot: " + e.getMessage());
        }
    }

}
