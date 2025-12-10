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

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

/**
 * ApplicationListener to log configuration snapshot when the application is ready.
 *
 * @author Your Name
 * @since x.x.x
 */
@Component
public class ConfigSnapshotApplicationListener implements ApplicationListener<ApplicationReadyEvent> {

    private final ConfigSnapshotService configSnapshotService;

    public ConfigSnapshotApplicationListener(ConfigSnapshotService configSnapshotService) {
        this.configSnapshotService = configSnapshotService;
    }

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        configSnapshotService.logConfigurationSnapshot();
    }
}
