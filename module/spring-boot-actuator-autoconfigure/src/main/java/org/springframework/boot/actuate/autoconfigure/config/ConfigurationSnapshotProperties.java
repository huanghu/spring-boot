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

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Configuration properties for the configuration snapshot feature.
 *
 * @author [Your Name]
 * @since [Project Version]
 */
@ConfigurationProperties(prefix = "spring.config-snapshot")
public class ConfigurationSnapshotProperties {

    /**
     * Whether to enable the configuration snapshot feature.
     */
    private boolean enabled = false;

    /**
     * Where to log the configuration snapshot.
     * Can be either "console" or "file".
     */
    private LogTo logTo = LogTo.CONSOLE;

    /**
     * List of property keys to include in the configuration snapshot.
     */
    private List<String> include;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public LogTo getLogTo() {
        return logTo;
    }

    public void setLogTo(LogTo logTo) {
        this.logTo = logTo;
    }

    public List<String> getInclude() {
        return include;
    }

    public void setInclude(List<String> include) {
        this.include = include;
    }

    public enum LogTo {
        CONSOLE, FILE
    }

}
