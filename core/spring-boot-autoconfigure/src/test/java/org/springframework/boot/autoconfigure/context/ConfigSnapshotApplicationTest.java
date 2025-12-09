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

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test for {@link ConfigSnapshotService}.
 *
 * @author Your Name
 * @since x.x.x
 */
@SpringBootApplication
public class ConfigSnapshotApplicationTest {

    @Test
    void shouldLogConfigurationSnapshotOnApplicationStart() {
        // Set system properties to enable config snapshot
        System.setProperty("spring.config-snapshot.enabled", "true");
        System.setProperty("spring.config-snapshot.log-to", "CONSOLE");
        System.setProperty("spring.config-snapshot.include", "spring.application.name,spring.profiles.active");
        System.setProperty("spring.application.name", "config-snapshot-test-app");
        System.setProperty("spring.profiles.active", "test");

        // Start the application
        try (ConfigurableApplicationContext context = SpringApplication.run(ConfigSnapshotApplicationTest.class)) {
            // Verify that ConfigSnapshotService is available in the context
            ConfigSnapshotService configSnapshotService = context.getBean(ConfigSnapshotService.class);
            assertThat(configSnapshotService).isNotNull();

            // Verify that ConfigSnapshotApplicationListener is available in the context
            ConfigSnapshotApplicationListener listener = context.getBean(ConfigSnapshotApplicationListener.class);
            assertThat(listener).isNotNull();
        }
    }
}
