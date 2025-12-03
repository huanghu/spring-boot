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

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import org.junit.jupiter.api.Test;
import org.springframework.boot.actuate.overview.AppOverviewEndpoint.AppOverviewDescriptor;
import java.util.function.Supplier;
import org.springframework.boot.info.BuildProperties;
import org.springframework.core.env.Environment;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link AppOverviewEndpoint}.
 *
 * @author Spring Boot Team
 */
class AppOverviewEndpointTests {

	private final MockEnvironment environment = new MockEnvironment();

	@Test
	void appOverviewWhenNoHealthAndNoBuildProperties() {
		AppOverviewEndpoint endpoint = new AppOverviewEndpoint(this.environment, null, null, true, true);
		AppOverviewDescriptor overview = endpoint.appOverview();
		assertThat(overview.application()).isEmpty();
		assertThat(overview.startup()).containsKeys("startTime", "uptime");
		assertThat(overview.profiles()).isEmpty();
		assertThat(overview.health()).containsEntry("status", "UNKNOWN");
	}

	private Supplier<Map<String, Object>> createHealthInfoSupplier(String status) {
		return () -> {
			Map<String, Object> info = new LinkedHashMap<>();
			info.put("status", status);
			return info;
		};
	}

	@Test
	void appOverviewWhenHealthIsProvided() {
		Supplier<Map<String, Object>> healthInfoSupplier = createHealthInfoSupplier("UP");
		AppOverviewEndpoint endpoint = new AppOverviewEndpoint(this.environment, null, healthInfoSupplier, true, true);
		AppOverviewDescriptor overview = endpoint.appOverview();
		assertThat(overview.health()).containsEntry("status", "UP");
	}

	@Test
	void appOverviewWhenBuildPropertiesAreProvided() {
		BuildProperties buildProperties = createBuildProperties("MyApp", "1.0.0");
		AppOverviewEndpoint endpoint = new AppOverviewEndpoint(this.environment, buildProperties, null, true, true);
		AppOverviewDescriptor overview = endpoint.appOverview();
		assertThat(overview.application()).containsEntry("name", "MyApp").containsEntry("version", "1.0.0");
	}

	@Test
	void appOverviewWhenProfilesAreActive() {
		this.environment.setActiveProfiles("dev", "test");
		AppOverviewEndpoint endpoint = new AppOverviewEndpoint(this.environment, null, null, true, true);
		AppOverviewDescriptor overview = endpoint.appOverview();
		assertThat(overview.profiles()).containsExactly("dev", "test");
	}

	@Test
	void appOverviewWhenApplicationInfoIsDisabled() {
		BuildProperties buildProperties = createBuildProperties("MyApp", "1.0.0");
		AppOverviewEndpoint endpoint = new AppOverviewEndpoint(this.environment, buildProperties, null, false, true);
		AppOverviewDescriptor overview = endpoint.appOverview();
		assertThat(overview.application()).isNull();
	}

	@Test
	void appOverviewWhenProfilesAreDisabled() {
		this.environment.setActiveProfiles("dev", "test");
		AppOverviewEndpoint endpoint = new AppOverviewEndpoint(this.environment, null, null, true, false);
		AppOverviewDescriptor overview = endpoint.appOverview();
		assertThat(overview.profiles()).isNull();
	}

	@Test
	void appOverviewWithAllFeaturesEnabled() {
		this.environment.setActiveProfiles("production");
		BuildProperties buildProperties = createBuildProperties("ProductionApp", "2.0.0");
		Supplier<Map<String, Object>> healthInfoSupplier = createHealthInfoSupplier("CUSTOM");
		AppOverviewEndpoint endpoint = new AppOverviewEndpoint(this.environment, buildProperties, healthInfoSupplier, true, true);
		AppOverviewDescriptor overview = endpoint.appOverview();
		assertThat(overview.application()).containsEntry("name", "ProductionApp").containsEntry("version", "2.0.0");
		assertThat(overview.startup()).containsKeys("startTime", "uptime");
		assertThat(overview.profiles()).containsExactly("production");
		assertThat(overview.health()).containsEntry("status", "CUSTOM");
	}

	private BuildProperties createBuildProperties(String name, String version) {
		Properties properties = new Properties();
		properties.setProperty("name", name);
		properties.setProperty("version", version);
		return new BuildProperties(properties);
	}

}
