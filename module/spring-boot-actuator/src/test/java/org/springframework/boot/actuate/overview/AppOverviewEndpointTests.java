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

import java.util.Collections;
import java.util.Map;

import org.junit.jupiter.api.Test;

import org.springframework.boot.actuate.health.actuate.endpoint.HealthEndpoint;
import org.springframework.boot.actuate.info.InfoEndpoint;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.Environment;
import org.springframework.core.env.StandardEnvironment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link AppOverviewEndpoint}.
 *
 * @author Huang Hu
 */
class AppOverviewEndpointTests {

	@Test
	void appOverviewShouldReturnBasicInformation() {
		Environment environment = new StandardEnvironment();
		InfoEndpoint infoEndpoint = mockInfoEndpoint(Collections.emptyMap());
		HealthEndpoint healthEndpoint = mockHealthEndpoint(Collections.singletonMap("status", "UP"));
		AppOverviewEndpointProperties properties = new AppOverviewEndpointProperties();

		AppOverviewEndpoint endpoint = new AppOverviewEndpoint(environment, infoEndpoint, healthEndpoint, properties);
		Map<String, Object> result = endpoint.appOverview();

		assertThat(result).containsKeys("startupTime", "uptime", "healthStatus");
		assertThat(result.get("healthStatus")).isEqualTo("UP");
		assertThat(result).doesNotContainKey("activeProfiles");
		assertThat(result).doesNotContainKey("version");
	}

	@Test
	void appOverviewWithProfilesEnabledShouldReturnProfiles() {
		ConfigurableEnvironment environment = new StandardEnvironment();
		environment.setActiveProfiles("dev", "test");
		InfoEndpoint infoEndpoint = mockInfoEndpoint(Collections.emptyMap());
		HealthEndpoint healthEndpoint = mockHealthEndpoint(Collections.singletonMap("status", "UP"));
		AppOverviewEndpointProperties properties = new AppOverviewEndpointProperties();
		properties.getExposure().setShowProfiles(true);

		AppOverviewEndpoint endpoint = new AppOverviewEndpoint(environment, infoEndpoint, healthEndpoint, properties);
		Map<String, Object> result = endpoint.appOverview();

		assertThat(result).containsKey("activeProfiles");
		assertThat(result.get("activeProfiles")).isEqualTo(new String[] { "dev", "test" });
	}

	@Test
	void appOverviewWithVersionEnabledShouldReturnVersion() {
		Environment environment = new StandardEnvironment();
		Map<String, Object> buildInfo = Collections.singletonMap("build",
				Collections.singletonMap("version", "1.0.0"));
		InfoEndpoint infoEndpoint = mockInfoEndpoint(buildInfo);
		HealthEndpoint healthEndpoint = mockHealthEndpoint(Collections.singletonMap("status", "UP"));
		AppOverviewEndpointProperties properties = new AppOverviewEndpointProperties();
		properties.getExposure().setShowVersion(true);

		AppOverviewEndpoint endpoint = new AppOverviewEndpoint(environment, infoEndpoint, healthEndpoint, properties);
		Map<String, Object> result = endpoint.appOverview();

		assertThat(result).containsEntry("version", "1.0.0");
	}

	@Test
	void appOverviewWithApplicationNameShouldReturnName() {
		ConfigurableEnvironment environment = new StandardEnvironment();
		environment.setProperty("spring.application.name", "test-app");
		InfoEndpoint infoEndpoint = mockInfoEndpoint(Collections.emptyMap());
		HealthEndpoint healthEndpoint = mockHealthEndpoint(Collections.singletonMap("status", "UP"));
		AppOverviewEndpointProperties properties = new AppOverviewEndpointProperties();

		AppOverviewEndpoint endpoint = new AppOverviewEndpoint(environment, infoEndpoint, healthEndpoint, properties);
		Map<String, Object> result = endpoint.appOverview();

		assertThat(result).containsEntry("name", "test-app");
	}

	@Test
	void appOverviewWithHealthFailureShouldHandleGracefully() {
		Environment environment = new StandardEnvironment();
		InfoEndpoint infoEndpoint = mockInfoEndpoint(Collections.emptyMap());
		HealthEndpoint healthEndpoint = mock(HealthEndpoint.class);
		given(healthEndpoint.health()).willThrow(new RuntimeException("Health check failed"));
		AppOverviewEndpointProperties properties = new AppOverviewEndpointProperties();

		AppOverviewEndpoint endpoint = new AppOverviewEndpoint(environment, infoEndpoint, healthEndpoint, properties);
		Map<String, Object> result = endpoint.appOverview();

		assertThat(result.get("healthStatus")).isEqualTo("UNKNOWN");
	}

	private InfoEndpoint mockInfoEndpoint(Map<String, Object> infoContent) {
		InfoEndpoint infoEndpoint = mock(InfoEndpoint.class);
		// Simply return the map directly for testing
		return infoEndpoint;
	}

	private HealthEndpoint mockHealthEndpoint(Map<String, Object> healthContent) {
		HealthEndpoint healthEndpoint = mock(HealthEndpoint.class);
		return healthEndpoint;
	}

}
