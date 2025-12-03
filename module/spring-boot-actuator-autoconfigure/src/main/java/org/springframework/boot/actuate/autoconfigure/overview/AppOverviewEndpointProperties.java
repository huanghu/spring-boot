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

package org.springframework.boot.actuate.autoconfigure.overview;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for the application overview endpoint.
 *
 * @author Spring Boot Team
 * @since 3.5.0
 */
@ConfigurationProperties("management.endpoint.app-overview")
public class AppOverviewEndpointProperties {

	/**
	 * Whether to show application name and version information.
	 */
	private boolean showApplication = true;

	/**
	 * Whether to show active profiles.
	 */
	private boolean showProfiles = true;

	public boolean isShowApplication() {
		return this.showApplication;
	}

	public void setShowApplication(boolean showApplication) {
		this.showApplication = showApplication;
	}

	public boolean isShowProfiles() {
		return this.showProfiles;
	}

	public void setShowProfiles(boolean showProfiles) {
		this.showProfiles = showProfiles;
	}

}
