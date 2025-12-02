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

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.test.util.TestPropertyValues;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link ConfigurationSnapshotAutoConfiguration}.
 *
 * @author Your Name
 */
class ConfigurationSnapshotAutoConfigurationTests {

    private AnnotationConfigApplicationContext context;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    @BeforeEach
    void setUp() {
        // Capture system output
        System.setOut(new java.io.PrintStream(new java.io.ByteArrayOutputStream()));
        System.setErr(new java.io.PrintStream(new java.io.ByteArrayOutputStream()));
    }

    @AfterEach
    void tearDown() {
        if (this.context != null) {
            this.context.close();
        }
        // Restore system output
        System.setOut(System.out);
        System.setErr(System.err);
    }

    @Test
    void defaultConfigurationDoesNotOutputSnapshot() throws IOException {
        // Given
        load(AutoConfig.class);

        // When
        context.refresh();

        // Then
        // No snapshot should be output
        assertThat(System.out.toString()).doesNotContain("Configuration Snapshot:");
    }

    @Test
    void enabledConfigurationWithIncludeOutputsSnapshot() throws IOException {
        // Given
        load(AutoConfig.class, 
            "spring.config-snapshot.enabled=true",
            "spring.config-snapshot.include=spring.profiles.active,spring.datasource.url,spring.cache.enabled",
            "spring.profiles.active=dev",
            "spring.datasource.url=jdbc:postgresql://localhost:5432/db",
            "spring.cache.enabled=true");

        // When
        context.refresh();

        // Then
        // Snapshot should be output to console
        String output = System.out.toString();
        assertThat(output).contains("Configuration Snapshot:");

        // Extract JSON snapshot from output
        String jsonSnapshot = output.substring(output.indexOf("{", output.indexOf("Configuration Snapshot:")));
        jsonSnapshot = jsonSnapshot.substring(0, jsonSnapshot.lastIndexOf("}") + 1);

        // Parse JSON snapshot
        ConfigurationSnapshot snapshot = objectMapper.readValue(jsonSnapshot, ConfigurationSnapshot.class);

        // Verify active profiles
        assertThat(snapshot.getActiveProfiles()).isEqualTo(Arrays.asList("dev"));

        // Verify properties
        assertThat(snapshot.getProperties()).containsEntry("spring.profiles.active", "dev");
        assertThat(snapshot.getProperties()).containsEntry("spring.datasource.url", "jdbc:postgresql://localhost:5432/db");
        assertThat(snapshot.getProperties()).containsEntry("spring.cache.enabled", "true");
    }

    @Test
    void enabledConfigurationWithEmptyIncludeOutputsOnlyActiveProfiles() throws IOException {
        // Given
        load(AutoConfig.class, 
            "spring.config-snapshot.enabled=true",
            "spring.config-snapshot.include=",
            "spring.profiles.active=dev");

        // When
        context.refresh();

        // Then
        // Snapshot should be output to console
        String output = System.out.toString();
        assertThat(output).contains("Configuration Snapshot:");

        // Extract JSON snapshot from output
        String jsonSnapshot = output.substring(output.indexOf("{", output.indexOf("Configuration Snapshot:")));
        jsonSnapshot = jsonSnapshot.substring(0, jsonSnapshot.lastIndexOf("}") + 1);

        // Parse JSON snapshot
        ConfigurationSnapshot snapshot = objectMapper.readValue(jsonSnapshot, ConfigurationSnapshot.class);

        // Verify active profiles
        assertThat(snapshot.getActiveProfiles()).isEqualTo(Arrays.asList("dev"));

        // Verify properties is empty
        assertThat(snapshot.getProperties()).isEmpty();
    }

    @Test
    void enabledConfigurationWithInvalidIncludeOutputsOnlyActiveProfiles() throws IOException {
        // Given
        load(AutoConfig.class, 
            "spring.config-snapshot.enabled=true",
            "spring.config-snapshot.include=invalid.property,nonexistent.property",
            "spring.profiles.active=dev");

        // When
        context.refresh();

        // Then
        // Snapshot should be output to console
        String output = System.out.toString();
        assertThat(output).contains("Configuration Snapshot:");

        // Extract JSON snapshot from output
        String jsonSnapshot = output.substring(output.indexOf("{", output.indexOf("Configuration Snapshot:")));
        jsonSnapshot = jsonSnapshot.substring(0, jsonSnapshot.lastIndexOf("}") + 1);

        // Parse JSON snapshot
        ConfigurationSnapshot snapshot = objectMapper.readValue(jsonSnapshot, ConfigurationSnapshot.class);

        // Verify active profiles
        assertThat(snapshot.getActiveProfiles()).isEqualTo(Arrays.asList("dev"));

        // Verify properties is empty
        assertThat(snapshot.getProperties()).isEmpty();
    }

    @Test
    void enabledConfigurationWithMultipleProfilesOutputsAllActiveProfiles() throws IOException {
        // Given
        load(AutoConfig.class, 
            "spring.config-snapshot.enabled=true",
            "spring.profiles.active=dev,featureX");

        // When
        context.refresh();

        // Then
        // Snapshot should be output to console
        String output = System.out.toString();
        assertThat(output).contains("Configuration Snapshot:");

        // Extract JSON snapshot from output
        String jsonSnapshot = output.substring(output.indexOf("{", output.indexOf("Configuration Snapshot:")));
        jsonSnapshot = jsonSnapshot.substring(0, jsonSnapshot.lastIndexOf("}") + 1);

        // Parse JSON snapshot
        ConfigurationSnapshot snapshot = objectMapper.readValue(jsonSnapshot, ConfigurationSnapshot.class);

        // Verify active profiles
        assertThat(snapshot.getActiveProfiles()).isEqualTo(Arrays.asList("dev", "featureX"));
    }

    @Test
    void enabledConfigurationWithLogToFileOutputsSnapshotToFile() throws IOException {
        // Given
        load(AutoConfig.class, 
            "spring.config-snapshot.enabled=true",
            "spring.config-snapshot.log-to=file",
            "spring.profiles.active=dev",
            "spring.datasource.url=jdbc:postgresql://localhost:5432/db");

        // When
        context.refresh();

        // Then
        // Snapshot should be written to file
        String output = System.out.toString();
        assertThat(output).contains("Configuration snapshot written to file:");

        // Extract filename from output
        String filename = output.substring(output.indexOf("config-snapshot-"), output.indexOf(".log") + 4);

        // Verify file exists
        File snapshotFile = new File(filename);
        assertThat(snapshotFile).exists();

        // Read file content
        String fileContent = Files.readString(snapshotFile.toPath(), StandardCharsets.UTF_8);

        // Parse JSON snapshot
        ConfigurationSnapshot snapshot = objectMapper.readValue(fileContent, ConfigurationSnapshot.class);

        // Verify active profiles
        assertThat(snapshot.getActiveProfiles()).isEqualTo(Arrays.asList("dev"));

        // Verify properties
        assertThat(snapshot.getProperties()).containsEntry("spring.profiles.active", "dev");
        assertThat(snapshot.getProperties()).containsEntry("spring.datasource.url", "jdbc:postgresql://localhost:5432/db");

        // Delete snapshot file
        snapshotFile.delete();
    }

    private void load(Class<?> config, String... environment) {
        this.context = new AnnotationConfigApplicationContext();
        this.context.register(config);
        TestPropertyValues.of(environment).applyTo(this.context);
    }

    @Configuration(proxyBeanMethods = false)
    @ImportAutoConfiguration(ConfigurationSnapshotAutoConfiguration.class)
    static class AutoConfig {

    }

    static class ConfigurationSnapshot {

        private String[] activeProfiles;
        private java.util.Map<String, Object> properties;

        public String[] getActiveProfiles() {
            return activeProfiles;
        }

        public void setActiveProfiles(String[] activeProfiles) {
            this.activeProfiles = activeProfiles;
        }

        public java.util.Map<String, Object> getProperties() {
            return properties;
        }

        public void setProperties(java.util.Map<String, Object> properties) {
            this.properties = properties;
        }

    }

}
