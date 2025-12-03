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
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.core.env.ConfigurableEnvironment;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link ConfigurationSnapshotAutoConfiguration}.
 *
 * @author [Your Name]
 * @since [Project Version]
 */
public class ConfigurationSnapshotAutoConfigurationTests {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ConfigurationSnapshotAutoConfiguration.class))
            .withBean(ConfigurableEnvironment.class, () -> new TestEnvironment())
            .withBean(ObjectMapper.class, () -> new ObjectMapper());

    @Test
    void shouldNotCreateBeansWhenDisabled() {
        this.contextRunner
                .withPropertyValues("spring.config-snapshot.enabled=false")
                .run((context) -> {
                    assertThat(context).doesNotHaveBean(ConfigurationSnapshotService.class);
                    assertThat(context).doesNotHaveBean(ConfigurationSnapshotEventListener.class);
                });
    }

    @Test
    void shouldCreateBeansWhenEnabled() {
        this.contextRunner
                .withPropertyValues("spring.config-snapshot.enabled=true")
                .run((context) -> {
                    assertThat(context).hasBean(ConfigurationSnapshotService.class);
                    assertThat(context).hasBean(ConfigurationSnapshotEventListener.class);
                });
    }

    @Test
    void shouldIncludeSpecifiedProperties() {
        this.contextRunner
                .withPropertyValues(
                        "spring.config-snapshot.enabled=true",
                        "spring.config-snapshot.include=spring.profiles.active,spring.datasource.url,spring.cache.enabled"
                )
                .run((context) -> {
                    ConfigurationSnapshotService service = context.getBean(ConfigurationSnapshotService.class);
                    // TODO: Add test for property inclusion
                });
    }

    // Test environment to simulate active profiles and properties
    private static class TestEnvironment extends org.springframework.core.env.AbstractEnvironment {

        private final java.util.Map<String, Object> properties = new java.util.HashMap<>();

        public TestEnvironment() {
            // Initialize with test properties
            properties.put("spring.profiles.active", "dev,featureX");
            properties.put("spring.datasource.url", "jdbc:postgresql://localhost:5432/db");
            properties.put("spring.cache.enabled", "true");
        }

        @Override
        public String[] getActiveProfiles() {
            return new String[] {"dev", "featureX"};
        }

        @Override
        public String getProperty(String key) {
            return properties.getOrDefault(key, null) != null ? properties.get(key).toString() : null;
        }

        @Override
        public String getProperty(String key, String defaultValue) {
            String value = getProperty(key);
            return value != null ? value : defaultValue;
        }

        @Override
        public <T> T getProperty(String key, Class<T> targetType) {
            Object value = properties.get(key);
            return targetType.isInstance(value) ? targetType.cast(value) : null;
        }

        @Override
        public <T> T getProperty(String key, Class<T> targetType, T defaultValue) {
            T value = getProperty(key, targetType);
            return value != null ? value : defaultValue;
        }

        @Override
        public String getRequiredProperty(String key) throws IllegalStateException {
            String value = getProperty(key);
            if (value == null) {
                throw new IllegalStateException("Required property '" + key + "' not found");
            }
            return value;
        }

        @Override
        public <T> T getRequiredProperty(String key, Class<T> targetType) throws IllegalStateException {
            T value = getProperty(key, targetType);
            if (value == null) {
                throw new IllegalStateException("Required property '" + key + "' not found");
            }
            return value;
        }

        @Override
        public boolean containsProperty(String key) {
            return properties.containsKey(key);
        }

        @Override
        public String resolvePlaceholders(String text) {
            // Simple placeholder resolution for testing purposes
            if (text == null) {
                return null;
            }
            java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("\\$\\{([^}]+)\\}");
            java.util.regex.Matcher matcher = pattern.matcher(text);
            java.lang.StringBuilder sb = new java.lang.StringBuilder();
            int lastMatchEnd = 0;
            while (matcher.find()) {
                sb.append(text.substring(lastMatchEnd, matcher.start()));
                String key = matcher.group(1);
                String value = getProperty(key, key);
                sb.append(value);
                lastMatchEnd = matcher.end();
            }
            sb.append(text.substring(lastMatchEnd));
            return sb.toString();
        }

        @Override
        public String resolveRequiredPlaceholders(String text) throws IllegalArgumentException {
            String resolved = resolvePlaceholders(text);
            if (resolved.contains("${"))) {
                throw new IllegalArgumentException("Unresolvable placeholder in '" + text + "'");
            }
            return resolved;
        }
    }

}
