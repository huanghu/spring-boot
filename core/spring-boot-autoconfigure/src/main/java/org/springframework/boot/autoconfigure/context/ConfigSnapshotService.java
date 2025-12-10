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
import java.util.List;
import java.util.Map;

/**
 * Service to generate and log configuration snapshots.
 *
 * @author Your Name
 * @since x.x.x
 */
public class ConfigSnapshotService {

    private final ConfigurationSnapshotProperties properties;
    private final Environment environment;
    private final ObjectMapper objectMapper;

    public ConfigSnapshotService(ConfigurationSnapshotProperties properties, Environment environment, ObjectMapper objectMapper) {
        this.properties = properties;
        this.environment = environment;
        this.objectMapper = objectMapper;
    }

    public void logConfigurationSnapshot() {
        try {
            Map<String, Object> snapshot = createSnapshot();
            String json = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(snapshot);
            
            switch (properties.getLogTo()) {
                case FILE -> writeToFile(json);
                case CONSOLE -> System.out.println(json);
            }
        } catch (JsonProcessingException e) {
            System.err.println("Failed to serialize configuration snapshot to JSON: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Failed to write configuration snapshot to file: " + e.getMessage());
        }
    }

    public Map<String, Object> createSnapshot() {
        Map<String, Object> snapshot = new HashMap<>();
        snapshot.put("activeProfiles", environment.getActiveProfiles());
        
        Map<String, String> includedProperties = new HashMap<>();
        List<String> includeKeys = properties.getInclude();
        
        if (!includeKeys.isEmpty() && environment instanceof ConfigurableEnvironment configurableEnvironment) {
            includeKeys.forEach(key -> {
                String value = configurableEnvironment.getProperty(key);
                if (StringUtils.hasText(value)) {
                    includedProperties.put(key, value);
                }
            });
        }
        
        snapshot.put("properties", includedProperties);
        return snapshot;
    }

    private void writeToFile(String json) throws IOException {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String fileName = "config-snapshot-" + timestamp + ".json";
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write(json);
        }
    }

}