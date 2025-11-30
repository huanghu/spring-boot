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

package org.springframework.boot.actuate.overview;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for {@link AppOverviewEndpoint}.
 *
 * @author Huang Hu
 * @since 4.0.0
 */
@ConfigurationProperties(prefix = "management.endpoint.app-overview")
public class AppOverviewEndpointProperties {

	/**
	 * Whether to enable the endpoint.
	 */
	private boolean enabled = true;

	/**
	 * Exposure options for the endpoint.
	 */
	private final ExposureOptions exposure = new ExposureOptions();

	public boolean isEnabled() {
		return this.enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public ExposureOptions getExposure() {
		return this.exposure;
	}

	/**
	 * Exposure options for the application overview endpoint.
	 */
	public static class ExposureOptions {

		/**
		 * Whether to show active profiles in the response.
		 */
		private boolean showProfiles = false;

		/**
		 * Whether to show version information in the response.
		 */
		private boolean showVersion = false;

		public boolean isShowProfiles() {
			return this.showProfiles;
		}

		public void setShowProfiles(boolean showProfiles) {
			this.showProfiles = showProfiles;
		}

		public boolean isShowVersion() {
			return this.showVersion;
		}

		public void setShowVersion(boolean showVersion) {
			this.showVersion = showVersion;
		}

	}

}
