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

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.StandardEnvironment;

import com.fasterxml.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link ConfigSnapshotService}.
 *
 * @author Your Name
 * @since x.x.x
 */
class ConfigSnapshotServiceTest {

    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;
    private final PrintStream originalErr = System.err;

    private ConfigurableEnvironment environment;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        System.setOut(new PrintStream(outContent));
        System.setErr(new PrintStream(outContent));

        environment = new StandardEnvironment();
        objectMapper = new ObjectMapper();
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
        System.setErr(originalErr);

        // Clean up any generated snapshot files
        try {
            List<File> snapshotFiles = Files.list(new File("").toPath())
                    .filter(path -> path.getFileName().toString().startsWith("config-snapshot-"))
                    .map(path -> path.toFile())
                    .collect(Collectors.toList());
            snapshotFiles.forEach(File::delete);
        } catch (IOException e) {
            // Ignore cleanup errors
        }
    }

    @Test
    void shouldCreateSnapshotWithActiveProfiles() {
        environment.setActiveProfiles("dev", "test");
        ConfigurationSnapshotProperties properties = new ConfigurationSnapshotProperties();
        properties.setEnabled(true);
        properties.setInclude(List.of());

        ConfigSnapshotService service = new ConfigSnapshotService(properties, environment, objectMapper);
        Map<String, Object> snapshot = service.createSnapshot();

        assertThat(snapshot).containsKey("activeProfiles");
        assertThat(snapshot.get("activeProfiles")).isEqualTo(new String[]{"dev", "test"});
        assertThat(snapshot).containsKey("properties");
        assertThat(snapshot.get("properties")).isEqualTo(Map.of());
    }

    @Test
    void shouldIncludeSpecifiedPropertiesInSnapshot() {
        environment.setActiveProfiles("prod");
        environment.getPropertySources().addLast(new MapPropertySource("test", Map.of(
                "spring.datasource.url", "jdbc:mysql://localhost:3306/mydb",
                "spring.cache.enabled", "true",
                "non.existent.property", null
        )));

        ConfigurationSnapshotProperties properties = new ConfigurationSnapshotProperties();
        properties.setEnabled(true);
        properties.setInclude(List.of("spring.datasource.url", "spring.cache.enabled", "non.existent.property"));

        ConfigSnapshotService service = new ConfigSnapshotService(properties, environment, objectMapper);
        Map<String, Object> snapshot = service.createSnapshot();

        assertThat(snapshot).containsKey("activeProfiles");
        assertThat(snapshot.get("activeProfiles")).isEqualTo(new String[]{"prod"});
        assertThat(snapshot).containsKey("properties");

        @SuppressWarnings("unchecked")
        Map<String, String> includedProperties = (Map<String, String>) snapshot.get("properties");
        assertThat(includedProperties).hasSize(2);
        assertThat(includedProperties).containsEntry("spring.datasource.url", "jdbc:mysql://localhost:3306/mydb");
        assertThat(includedProperties).containsEntry("spring.cache.enabled", "true");
        assertThat(includedProperties).doesNotContainKey("non.existent.property");
    }

    @Test
    void shouldLogToConsoleWhenConfigured() throws IOException {
        environment.setActiveProfiles("dev");
        environment.getPropertySources().addLast(new MapPropertySource("test", Map.of(
                "spring.application.name", "test-app"
        )));

        ConfigurationSnapshotProperties properties = new ConfigurationSnapshotProperties();
        properties.setEnabled(true);
        properties.setLogTo(ConfigurationSnapshotProperties.LogTo.CONSOLE);
        properties.setInclude(List.of("spring.application.name"));

        ConfigSnapshotService service = new ConfigSnapshotService(properties, environment, objectMapper);
        service.logConfigurationSnapshot();

        String output = outContent.toString();
        assertThat(output).contains("activeProfiles");
        assertThat(output).contains("dev");
        assertThat(output).contains("properties");
        assertThat(output).contains("spring.application.name");
        assertThat(output).contains("test-app");
    }

    @Test
    void shouldLogToFileWhenConfigured() throws IOException {
        environment.setActiveProfiles("dev");
        environment.getPropertySources().addLast(new MapPropertySource("test", Map.of(
                "spring.application.name", "test-app"
        )));

        ConfigurationSnapshotProperties properties = new ConfigurationSnapshotProperties();
        properties.setEnabled(true);
        properties.setLogTo(ConfigurationSnapshotProperties.LogTo.FILE);
        properties.setInclude(List.of("spring.application.name"));

        ConfigSnapshotService service = new ConfigSnapshotService(properties, environment, objectMapper);
        service.logConfigurationSnapshot();

        // Verify a snapshot file was created
        List<File> snapshotFiles = Files.list(new File("").toPath())
                .filter(path -> path.getFileName().toString().startsWith("config-snapshot-"))
                .map(path -> path.toFile())
                .collect(Collectors.toList());
        assertThat(snapshotFiles).hasSize(1);

        // Verify the file contains the expected content
        File snapshotFile = snapshotFiles.get(0);
        String content = Files.readString(snapshotFile.toPath());
        assertThat(content).contains("activeProfiles");
        assertThat(content).contains("dev");
        assertThat(content).contains("properties");
        assertThat(content).contains("spring.application.name");
        assertThat(content).contains("test-app");
    }

    @Test
    void shouldHandleJsonSerializationErrorsGracefully() {
        environment.setActiveProfiles("dev");

        // Use an ObjectMapper that throws an error for serialization
        ObjectMapper failingObjectMapper = new ObjectMapper() {
            @Override
            public String writeValueAsString(Object value) {
                throw new RuntimeException("Serialization error");
            }
        };

        ConfigurationSnapshotProperties properties = new ConfigurationSnapshotProperties();
        properties.setEnabled(true);
        properties.setLogTo(ConfigurationSnapshotProperties.LogTo.CONSOLE);

        ConfigSnapshotService service = new ConfigSnapshotService(properties, environment, failingObjectMapper);
        service.logConfigurationSnapshot();

        String output = outContent.toString();
        assertThat(output).contains("Failed to serialize configuration snapshot to JSON");
    }
}