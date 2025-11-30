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

package org.springframework.boot.actuate.autoconfigure.endpoint;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for {@link org.springframework.boot.actuate.endpoint.AppOverviewEndpoint}.
 *
 * @author Huang Hu
 * @since 3.3.0
 */
@ConfigurationProperties("management.endpoint.app-overview")
public class AppOverviewEndpointProperties {

    /**
     * Whether to enable the endpoint.
     */
    private boolean enabled = true;

    /**
     * Whether to show the application version in the endpoint response.
     */
    private boolean showVersion = true;

    /**
     * Whether to show the active Spring profiles in the endpoint response.
     */
    private boolean showProfiles = true;

    public boolean isEnabled() {
        return this.enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isShowVersion() {
        return this.showVersion;
    }

    public void setShowVersion(boolean showVersion) {
        this.showVersion = showVersion;
    }

    public boolean isShowProfiles() {
        return this.showProfiles;
    }

    public void setShowProfiles(boolean showProfiles) {
        this.showProfiles = showProfiles;
    }
}
