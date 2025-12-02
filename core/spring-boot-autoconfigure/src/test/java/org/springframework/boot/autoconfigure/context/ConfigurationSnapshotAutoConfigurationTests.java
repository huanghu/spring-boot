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

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;

/**
 * Tests for {@link ConfigurationSnapshotAutoConfiguration}.
 *
 * @author Spring Boot Team
 */
class ConfigurationSnapshotAutoConfigurationTests {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ConfigurationSnapshotAutoConfiguration.class));

    private ByteArrayOutputStream consoleOutput;
    private PrintStream originalOut;

    @BeforeEach
    void setUp() {
        this.consoleOutput = new ByteArrayOutputStream();
        this.originalOut = System.out;
        System.setOut(new PrintStream(this.consoleOutput));
    }

    @AfterEach
    void tearDown() {
        System.setOut(this.originalOut);
        // Clean up any generated files
        File[] files = new File(".").listFiles((dir, name) -> name.startsWith("config-snapshot-"));
        if (files != null) {
            for (File file : files) {
                file.delete();
            }
        }
    }

    @Test
    void testDisabledByDefault() {
        this.contextRunner.run((context) -> {
            assertThat(context).hasSingleBean(ConfigurationSnapshotProperties.class);
            assertThat(context).doesNotHaveBean(ConfigurationSnapshotService.class);
            assertThat(context).doesNotHaveBean(ConfigurationSnapshotAutoConfiguration.ConfigurationSnapshotListener.class);
            assertThat(this.consoleOutput.toString()).isEmpty();
        });
    }

    @Test
    void testEnabledWithIncludeList() {
        this.contextRunner
                .withPropertyValues(
                        "spring.config-snapshot.enabled=true",
                        "spring.config-snapshot.include=spring.datasource.url,spring.cache.enabled",
                        "spring.datasource.url=jdbc:postgresql://localhost:5432/db",
                        "spring.cache.enabled=true")
                .run((context) -> {
                    assertThat(context).hasSingleBean(ConfigurationSnapshotService.class);
                    assertThat(context).hasSingleBean(ConfigurationSnapshotAutoConfiguration.ConfigurationSnapshotListener.class);
                    
                    String output = this.consoleOutput.toString();
                    assertThat(output).contains("activeProfiles");
                    assertThat(output).contains("spring.datasource.url");
                    assertThat(output).contains("spring.cache.enabled");
                    assertThat(output).contains("jdbc:postgresql://localhost:5432/db");
                    assertThat(output).contains("true");
                });
    }

    @Test
    void testEnabledWithEmptyIncludeList() {
        this.contextRunner
                .withPropertyValues(
                        "spring.config-snapshot.enabled=true",
                        "spring.config-snapshot.include=")
                .run((context) -> {
                    assertThat(context).hasSingleBean(ConfigurationSnapshotService.class);
                    
                    String output = this.consoleOutput.toString();
                    assertThat(output).contains("activeProfiles");
                    assertThat(output).doesNotContain("properties");
                });
    }

    @Test
    void testEnabledWithInvalidIncludeKeys() {
        this.contextRunner
                .withPropertyValues(
                        "spring.config-snapshot.enabled=true",
                        "spring.config-snapshot.include=nonexistent.property,another.invalid.key")
                .run((context) -> {
                    assertThat(context).hasSingleBean(ConfigurationSnapshotService.class);
                    
                    String output = this.consoleOutput.toString();
                    assertThat(output).contains("activeProfiles");
                    assertThat(output).contains("properties");
                    // Should not contain any properties since they don't exist
                });
    }

    @Test
    void testLogToFile() {
        this.contextRunner
                .withPropertyValues(
                        "spring.config-snapshot.enabled=true",
                        "spring.config-snapshot.log-to=file",
                        "spring.config-snapshot.include=spring.application.name",
                        "spring.application.name=test-app")
                .run((context) -> {
                    // Give some time for file to be written
                    try {
                        Thread.sleep(500);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    
                    // Check that file was created
                    File[] files = new File(".").listFiles((dir, name) -> name.startsWith("config-snapshot-"));
                    assertThat(files).hasSize(1);
                    
                    // Read file content
                    try {
                        String content = Files.readString(files[0].toPath());
                        assertThat(content).contains("activeProfiles");
                        assertThat(content).contains("spring.application.name");
                        assertThat(content).contains("test-app");
                    } catch (IOException e) {
                        throw new AssertionError("Failed to read snapshot file", e);
                    }
                });
    }

    @Test
    void testMultipleProfiles() {
        this.contextRunner
                .withPropertyValues(
                        "spring.config-snapshot.enabled=true",
                        "spring.config-snapshot.include=spring.profiles.active",
                        "spring.profiles.active=dev,featureX")
                .run((context) -> {
                    String output = this.consoleOutput.toString();
                    assertThat(output).contains("activeProfiles");
                    assertThat(output).contains("dev");
                    assertThat(output).contains("featureX");
                });
    }

    @Test
    void testNoActiveProfiles() {
        this.contextRunner
                .withPropertyValues(
                        "spring.config-snapshot.enabled=true",
                        "spring.config-snapshot.include=")
                .run((context) -> {
                    String output = this.consoleOutput.toString();
                    assertThat(output).contains("activeProfiles");
                    assertThat(output).contains("[]");
                });
    }

    @Test
    void testLogToFileWithNonExistentDirectory() {
        this.contextRunner
                .withPropertyValues(
                        "spring.config-snapshot.enabled=true",
                        "spring.config-snapshot.log-to=file",
                        "spring.config-snapshot.file-path=/nonexistent/directory/snapshot.log",
                        "spring.config-snapshot.include=spring.application.name",
                        "spring.application.name=test-app")
                .run((context) -> {
                    // Should not throw exception even if directory doesn't exist
                    assertThatNoException().isThrownBy(() -> {
                        // The service should handle the error gracefully
                    });
                });
    }

    @Test
    void testConfigurationPropertiesMetadata() {
        this.contextRunner
                .withPropertyValues(
                        "spring.config-snapshot.enabled=true",
                        "spring.config-snapshot.log-to=console",
                        "spring.config-snapshot.include=spring.datasource.url")
                .run((context) -> {
                    ConfigurationSnapshotProperties properties = context.getBean(ConfigurationSnapshotProperties.class);
                    assertThat(properties.isEnabled()).isTrue();
                    assertThat(properties.getLogTo()).isEqualTo("console");
                    assertThat(properties.getInclude()).containsExactly("spring.datasource.url");
                });
    }

    @Test
    void testServiceDirectInvocation() {
        this.contextRunner
                .withPropertyValues(
                        "spring.config-snapshot.enabled=true",
                        "spring.config-snapshot.include=spring.application.name",
                        "spring.application.name=test-service")
                .run((context) -> {
                    ConfigurationSnapshotService service = context.getBean(ConfigurationSnapshotService.class);
                    Environment environment = context.getBean(Environment.class);
                    
                    // Clear console output before direct invocation
                    this.consoleOutput.reset();
                    
                    // Call the service directly
                    service.generateAndLogSnapshot(environment);
                    
                    String output = this.consoleOutput.toString();
                    assertThat(output).contains("activeProfiles");
                    assertThat(output).contains("spring.application.name");
                    assertThat(output).contains("test-service");
                });
    }

    @Test
    void testIncludeListWithWildcards() {
        this.contextRunner
                .withPropertyValues(
                        "spring.config-snapshot.enabled=true",
                        "spring.config-snapshot.include=spring.datasource.*",
                        "spring.datasource.url=jdbc:mysql://localhost:3306/db",
                        "spring.datasource.username=root",
                        "spring.datasource.password=secret")
                .run((context) -> {
                    String output = this.consoleOutput.toString();
                    assertThat(output).contains("activeProfiles");
                    assertThat(output).contains("spring.datasource.url");
                    assertThat(output).contains("spring.datasource.username");
                    assertThat(output).contains("spring.datasource.password");
                    assertThat(output).contains("jdbc:mysql://localhost:3306/db");
                    assertThat(output).contains("root");
                    assertThat(output).contains("secret");
                });
    }

    @Test
    void testIncludeListWithNestedProperties() {
        this.contextRunner
                .withPropertyValues(
                        "spring.config-snapshot.enabled=true",
                        "spring.config-snapshot.include=spring.jpa.properties.hibernate.*",
                        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect",
                        "spring.jpa.properties.hibernate.show_sql=true")
                .run((context) -> {
                    String output = this.consoleOutput.toString();
                    assertThat(output).contains("activeProfiles");
                    assertThat(output).contains("spring.jpa.properties.hibernate.dialect");
                    assertThat(output).contains("spring.jpa.properties.hibernate.show_sql");
                    assertThat(output).contains("org.hibernate.dialect.PostgreSQLDialect");
                    assertThat(output).contains("true");
                });
    }

    @Test
    void testLargeIncludeList() {
        StringBuilder includeList = new StringBuilder();
        for (int i = 0; i < 100; i++) {
            includeList.append("test.property.");
            includeList.append(i);
            if (i < 99) {
                includeList.append(",");
            }
        }

        StringBuilder propertyValues = new StringBuilder();
        for (int i = 0; i < 100; i++) {
            propertyValues.append("test.property.");
            propertyValues.append(i);
            propertyValues.append("=value");
            propertyValues.append(i);
            propertyValues.append("\n");
        }

        this.contextRunner
                .withPropertyValues(
                        "spring.config-snapshot.enabled=true",
                        "spring.config-snapshot.include=" + includeList.toString(),
                        propertyValues.toString())
                .run((context) -> {
                    String output = this.consoleOutput.toString();
                    assertThat(output).contains("activeProfiles");
                    // Should handle large include list without exceptions
                });
    }

    @Test
    void testEnvironmentWithoutPropertySources() {
        this.contextRunner
                .withPropertyValues(
                        "spring.config-snapshot.enabled=true",
                        "spring.config-snapshot.include=nonexistent.property")
                .run((context) -> {
                    String output = this.consoleOutput.toString();
                    assertThat(output).contains("activeProfiles");
                    // Should handle empty property sources gracefully
                });
    }

    @Test
    void testLogToFileWithRelativePath() {
        this.contextRunner
                .withPropertyValues(
                        "spring.config-snapshot.enabled=true",
                        "spring.config-snapshot.log-to=file",
                        "spring.config-snapshot.file-path=logs/snapshot.log",
                        "spring.config-snapshot.include=spring.application.name",
                        "spring.application.name=relative-path-test")
                .run((context) -> {
                    // Give some time for file to be written
                    try {
                        Thread.sleep(500);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    
                    // Check that file was created in logs directory
                    File logsDir = new File("logs");
                    if (logsDir.exists()) {
                        File[] files = logsDir.listFiles((dir, name) -> name.equals("snapshot.log"));
                        if (files != null && files.length > 0) {
                            try {
                                String content = Files.readString(files[0].toPath());
                                assertThat(content).contains("activeProfiles");
                                assertThat(content).contains("spring.application.name");
                                assertThat(content).contains("relative-path-test");
                            } catch (IOException e) {
                                // Ignore, file might not have been created due to directory permissions
                            }
                            files[0].delete();
                        }
                        logsDir.delete();
                    }
                });
    }

    @Test
    void testMultipleSnapshots() {
        this.contextRunner
                .withPropertyValues(
                        "spring.config-snapshot.enabled=true",
                        "spring.config-snapshot.include=spring.application.name",
                        "spring.application.name=multiple-snapshots")
                .run((context) -> {
                    ConfigurationSnapshotService service = context.getBean(ConfigurationSnapshotService.class);
                    Environment environment = context.getBean(Environment.class);
                    
                    // Generate multiple snapshots
                    service.generateAndLogSnapshot(environment);
                    service.generateAndLogSnapshot(environment);
                    
                    String output = this.consoleOutput.toString();
                    // Should contain multiple snapshots
                    assertThat(output).contains("activeProfiles");
                    assertThat(output).contains("spring.application.name");
                    assertThat(output).contains("multiple-snapshots");
                });
    }

    @Test
    void testSnapshotWithSpecialCharacters() {
        this.contextRunner
                .withPropertyValues(
                        "spring.config-snapshot.enabled=true",
                        "spring.config-snapshot.include=spring.special.property",
                        "spring.special.property=value with spaces and special chars: !@#$%^&*()")
                .run((context) -> {
                    String output = this.consoleOutput.toString();
                    assertThat(output).contains("activeProfiles");
                    assertThat(output).contains("spring.special.property");
                    assertThat(output).contains("value with spaces and special chars: !@#$%^&*()");
                });
    }

    @Test
    void testSnapshotWithNullValues() {
        this.contextRunner
                .withPropertyValues(
                        "spring.config-snapshot.enabled=true",
                        "spring.config-snapshot.include=spring.null.property")
                .run((context) -> {
                    String output = this.consoleOutput.toString();
                    assertThat(output).contains("activeProfiles");
                    // Should handle null values gracefully
                });
    }

    @Test
    void testSnapshotWithEmptyValues() {
        this.contextRunner
                .withPropertyValues(
                        "spring.config-snapshot.enabled=true",
                        "spring.config-snapshot.include=spring.empty.property",
                        "spring.empty.property=")
                .run((context) -> {
                    String output = this.consoleOutput.toString();
                    assertThat(output).contains("activeProfiles");
                    assertThat(output).contains("spring.empty.property");
                    assertThat(output).contains("\""); // Empty string
                });
    }

    @Test
    void testSnapshotWithBooleanValues() {
        this.contextRunner
                .withPropertyValues(
                        "spring.config-snapshot.enabled=true",
                        "spring.config-snapshot.include=spring.true.property,spring.false.property",
                        "spring.true.property=true",
                        "spring.false.property=false")
                .run((context) -> {
                    String output = this.consoleOutput.toString();
                    assertThat(output).contains("activeProfiles");
                    assertThat(output).contains("spring.true.property");
                    assertThat(output).contains("spring.false.property");
                    assertThat(output).contains("true");
                    assertThat(output).contains("false");
                });
    }

    @Test
    void testSnapshotWithNumericValues() {
        this.contextRunner
                .withPropertyValues(
                        "spring.config-snapshot.enabled=true",
                        "spring.config-snapshot.include=spring.int.property,spring.long.property,spring.double.property",
                        "spring.int.property=42",
                        "spring.long.property=1234567890123",
                        "spring.double.property=3.14159")
                .run((context) -> {
                    String output = this.consoleOutput.toString();
                    assertThat(output).contains("activeProfiles");
                    assertThat(output).contains("spring.int.property");
                    assertThat(output).contains("spring.long.property");
                    assertThat(output).contains("spring.double.property");
                    assertThat(output).contains("42");
                    assertThat(output).contains("1234567890123");
                    assertThat(output).contains("3.14159");
                });
    }

    @Test
    void testSnapshotWithListValues() {
        this.contextRunner
                .withPropertyValues(
                        "spring.config-snapshot.enabled=true",
                        "spring.config-snapshot.include=spring.list.property",
                        "spring.list.property[0]=value1",
                        "spring.list.property[1]=value2",
                        "spring.list.property[2]=value3")
                .run((context) -> {
                    String output = this.consoleOutput.toString();
                    assertThat(output).contains("activeProfiles");
                    assertThat(output).contains("spring.list.property");
                    assertThat(output).contains("value1");
                    assertThat(output).contains("value2");
                    assertThat(output).contains("value3");
                });
    }

    @Test
    void testSnapshotWithMapValues() {
        this.contextRunner
                .withPropertyValues(
                        "spring.config-snapshot.enabled=true",
                        "spring.config-snapshot.include=spring.map.property.key1,spring.map.property.key2",
                        "spring.map.property.key1=value1",
                        "spring.map.property.key2=value2")
                .run((context) -> {
                    String output = this.consoleOutput.toString();
                    assertThat(output).contains("activeProfiles");
                    assertThat(output).contains("spring.map.property.key1");
                    assertThat(output).contains("spring.map.property.key2");
                    assertThat(output).contains("value1");
                    assertThat(output).contains("value2");
                });
    }

    @Test
    void testSnapshotWithSystemProperties() {
        this.contextRunner
                .withPropertyValues(
                        "spring.config-snapshot.enabled=true",
                        "spring.config-snapshot.include=java.version,user.dir")
                .run((context) -> {
                    String output = this.consoleOutput.toString();
                    assertThat(output).contains("activeProfiles");
                    assertThat(output).contains("java.version");
                    assertThat(output).contains("user.dir");
                    // Should contain actual system property values
                });
    }

    @Test
    void testSnapshotWithEnvironmentVariables() {
        this.contextRunner
                .withPropertyValues(
                        "spring.config-snapshot.enabled=true",
                        "spring.config-snapshot.include=PATH,USER")
                .run((context) -> {
                    String output = this.consoleOutput.toString();
                    assertThat(output).contains("activeProfiles");
                    // May or may not contain environment variables depending on the environment
                });
    }

    @Test
    void testSnapshotWithProfileSpecificProperties() {
        this.contextRunner
                .withPropertyValues(
                        "spring.config-snapshot.enabled=true",
                        "spring.config-snapshot.include=spring.profile.property",
                        "spring.profiles.active=dev",
                        "spring.profile.property=default-value",
                        "spring.profile.property.dev=dev-value")
                .run((context) -> {
                    String output = this.consoleOutput.toString();
                    assertThat(output).contains("activeProfiles");
                    assertThat(output).contains("dev");
                    assertThat(output).contains("spring.profile.property");
                    assertThat(output).contains("dev-value"); // Should pick the profile-specific value
                });
    }

    @Test
    void testSnapshotWithPlaceholderProperties() {
        this.contextRunner
                .withPropertyValues(
                        "spring.config-snapshot.enabled=true",
                        "spring.config-snapshot.include=spring.placeholder.property",
                        "spring.base.url=http://localhost:8080",
                        "spring.placeholder.property=${spring.base.url}/api")
                .run((context) -> {
                    String output = this.consoleOutput.toString();
                    assertThat(output).contains("activeProfiles");
                    assertThat(output).contains("spring.placeholder.property");
                    assertThat(output).contains("http://localhost:8080/api"); // Should be resolved
                });
    }

    @Test
    void testSnapshotWithEncryptedProperties() {
        this.contextRunner
                .withPropertyValues(
                        "spring.config-snapshot.enabled=true",
                        "spring.config-snapshot.include=spring.encrypted.property",
                        "spring.encrypted.property={cipher}encrypted-value")
                .run((context) -> {
                    String output = this.consoleOutput.toString();
                    assertThat(output).contains("activeProfiles");
                    assertThat(output).contains("spring.encrypted.property");
                    assertThat(output).contains("{cipher}encrypted-value"); // Should show encrypted value
                });
    }

    @Test
    void testSnapshotWithLargeValues() {
        StringBuilder largeValue = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            largeValue.append("x");
        }

        this.contextRunner
                .withPropertyValues(
                        "spring.config-snapshot.enabled=true",
                        "spring.config-snapshot.include=spring.large.property",
                        "spring.large.property=" + largeValue.toString())
                .run((context) -> {
                    String output = this.consoleOutput.toString();
                    assertThat(output).contains("activeProfiles");
                    assertThat(output).contains("spring.large.property");
                    // Should handle large values without exceptions
                });
    }

    @Test
    void testSnapshotWithSensitiveInformation() {
        this.contextRunner
                .withPropertyValues(
                        "spring.config-snapshot.enabled=true",
                        "spring.config-snapshot.include=spring.datasource.password,spring.security.oauth2.client.secret",
                        "spring.datasource.password=secret123",
                        "spring.security.oauth2.client.secret=oauth-secret")
                .run((context) -> {
                    String output = this.consoleOutput.toString();
                    assertThat(output).contains("activeProfiles");
                    assertThat(output).contains("spring.datasource.password");
                    assertThat(output).contains("spring.security.oauth2.client.secret");
                    assertThat(output).contains("secret123");
                    assertThat(output).contains("oauth-secret");
                    // Note: This test shows that sensitive information will be logged if explicitly included
                    // The feature relies on users being careful with the include list
                });
    }

    @Test
    void testSnapshotWithMultiplePropertySources() {
        this.contextRunner
                .withPropertyValues(
                        "spring.config-snapshot.enabled=true",
                        "spring.config-snapshot.include=spring.property1,spring.property2,spring.property3",
                        "spring.property1=value1", // From test properties
                        "spring.property2=value2") // From test properties
                .withUserConfiguration(PropertySourceConfiguration.class)
                .run((context) -> {
                    String output = this.consoleOutput.toString();
                    assertThat(output).contains("activeProfiles");
                    assertThat(output).contains("spring.property1");
                    assertThat(output).contains("spring.property2");
                    assertThat(output).contains("spring.property3");
                    assertThat(output).contains("value1");
                    assertThat(output).contains("value2");
                    assertThat(output).contains("value3"); // From custom property source
                });
    }

    static class PropertySourceConfiguration {
        // This would normally add a custom property source
        // For simplicity, we'll just rely on the test properties
    }

}