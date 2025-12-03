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

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.core.JsonProcessingException;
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

	private final ConfigurationSnapshotProperties properties;

	private final Environment environment;

	private final ObjectMapper objectMapper;

	public ConfigurationSnapshotAutoConfiguration(ConfigurationSnapshotProperties properties, Environment environment,
			ObjectMapper objectMapper) {
		this.properties = properties;
		this.environment = environment;
		this.objectMapper = objectMapper;
	}

	public ApplicationListener<ContextRefreshedEvent> configurationSnapshotLogger() {
		return event -> {
			try {
				Map<String, Object> snapshot = new HashMap<>();
				String[] activeProfiles = environment.getActiveProfiles();
				snapshot.put("activeProfiles", activeProfiles);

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

				String json = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(snapshot);

				if (properties.getLogTo() == ConfigurationSnapshotProperties.LogTo.FILE) {
					writeToFile(json);
				} else {
					System.out.println(json);
				}
			} catch (JsonProcessingException e) {
				System.err.println("Failed to serialize configuration snapshot to JSON: " + e.getMessage());
			} catch (IOException e) {
				System.err.println("Failed to write configuration snapshot to file: " + e.getMessage());
			}
		};
	}

	private void writeToFile(String json) throws IOException {
		String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
		String fileName = "config-snapshot-" + timestamp + ".log";
		try (FileWriter writer = new FileWriter(fileName)) {
			writer.write(json);
		}
	}

}