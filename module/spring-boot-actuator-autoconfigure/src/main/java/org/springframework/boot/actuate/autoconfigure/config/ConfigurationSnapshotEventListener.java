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

import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;

/**
 * Event listener that triggers the configuration snapshot generation after the application context is refreshed.
 *
 * @author [Your Name]
 * @since [Project Version]
 */
public class ConfigurationSnapshotEventListener implements ApplicationListener<ContextRefreshedEvent> {

    private final ConfigurationSnapshotService configurationSnapshotService;

    public ConfigurationSnapshotEventListener(ConfigurationSnapshotService configurationSnapshotService) {
        this.configurationSnapshotService = configurationSnapshotService;
    }

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        // Generate configuration snapshot after context is refreshed
        configurationSnapshotService.generateSnapshot();
    }

}
