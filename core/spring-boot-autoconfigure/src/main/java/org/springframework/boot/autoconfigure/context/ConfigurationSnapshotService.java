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

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Service for generating and logging configuration snapshots.
 *
 * @author Your Name
 * @since 3.3.0
 */
@Component
public class ConfigurationSnapshotService {

    private final ConfigurationSnapshotProperties properties;
    private final Environment environment;
    private final ObjectMapper objectMapper;

    public ConfigurationSnapshotService(ConfigurationSnapshotProperties properties, Environment environment) {
        this.properties = properties;
        this.environment = environment;
        this.objectMapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    }

    /**
     * Generates and logs the configuration snapshot.
     */
    public void logConfigurationSnapshot() {
        if (!properties.isEnabled()) {
            return;
        }

        Map<String, Object> snapshot = generateSnapshot();

        try {
            String json = objectMapper.writeValueAsString(snapshot);

            if (properties.getLogTo() == ConfigurationSnapshotProperties.LogTo.CONSOLE) {
                System.out.println("Configuration Snapshot:");
                System.out.println(json);
            } else {
                writeToFile(json);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to generate configuration snapshot", e);
        }
    }

    private Map<String, Object> generateSnapshot() {
        Map<String, Object> snapshot = new HashMap<>();

        // Add active profiles
        String[] activeProfiles = environment.getActiveProfiles();
        snapshot.put("activeProfiles", activeProfiles);

        // Add specified properties
        Map<String, String> propertiesMap = new HashMap<>();
        for (String key : properties.getInclude()) {
            if (environment.containsProperty(key)) {
                propertiesMap.put(key, environment.getProperty(key));
            }
        }
        snapshot.put("properties", propertiesMap);

        return snapshot;
    }

    private void writeToFile(String json) throws IOException {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        String filename = "config-snapshot-" + timestamp + ".log";
        File file = new File(filename);

        try (FileWriter writer = new FileWriter(file)) {
            writer.write(json);
        }

        System.out.println("Configuration snapshot written to file: " + file.getAbsolutePath());
    }

}
