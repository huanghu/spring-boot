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

import java.util.Map;

import org.junit.jupiter.api.Test;

import org.springframework.boot.actuate.overview.AppOverviewEndpoint;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.runner.ReactiveWebApplicationContextRunner;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for {@link AppOverviewEndpointAutoConfiguration}.
 *
 * @author Huang Hu
 */
class AppOverviewEndpointAutoConfigurationIntegrationTests {

	private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
			.withConfiguration(AutoConfigurations.of(AppOverviewEndpointAutoConfiguration.class));

	private final WebApplicationContextRunner servletContextRunner = new WebApplicationContextRunner()
			.withConfiguration(AutoConfigurations.of(AppOverviewEndpointAutoConfiguration.class));

	private final ReactiveWebApplicationContextRunner reactiveContextRunner = new ReactiveWebApplicationContextRunner()
			.withConfiguration(AutoConfigurations.of(AppOverviewEndpointAutoConfiguration.class));

	@Test
	void endpointShouldNotBeRegisteredWhenEnabledIsFalse() {
		this.contextRunner.withPropertyValues("management.endpoint.app-overview.enabled=false")
				.run((context) -> {
					assertThat(context).doesNotHaveBean(AppOverviewEndpoint.class);
				});
	}

	@Test
	void endpointShouldBeRegisteredWhenEnabledIsTrue() {
		this.contextRunner.run((context) -> {
			assertThat(context).hasSingleBean(AppOverviewEndpoint.class);
		});
	}

	@Test
	void endpointPropertiesShouldBeAvailable() {
		this.contextRunner.run((context) -> {
			assertThat(context.getBean(AppOverviewEndpoint.class)).isNotNull();
		});
	}

	@Test
	void appOverviewShouldReturnExpectedFieldsWhenAccessed() {
		this.servletContextRunner.withPropertyValues("spring.application.name=test-app")
				.withUserConfiguration(TestConfig.class)
				.run((context) -> {
					AppOverviewEndpoint endpoint = context.getBean(AppOverviewEndpoint.class);
					Map<String, Object> result = endpoint.appOverview();
					assertThat(result).containsKeys("name", "startupTime", "uptime", "healthStatus");
					assertThat(result.get("name")).isEqualTo("test-app");
				});
	}

	@Test
	void profilesShouldNotBeExposedByDefault() {
		this.contextRunner.withPropertyValues("spring.profiles.active=test,dev")
				.run((context) -> {
					AppOverviewEndpoint endpoint = context.getBean(AppOverviewEndpoint.class);
					Map<String, Object> result = endpoint.appOverview();
					assertThat(result).doesNotContainKey("activeProfiles");
				});
	}

	@Test
	void profilesShouldBeExposedWhenConfigured() {
		this.contextRunner.withPropertyValues("spring.profiles.active=test,dev",
				"management.endpoint.app-overview.exposure.show-profiles=true")
				.run((context) -> {
					AppOverviewEndpoint endpoint = context.getBean(AppOverviewEndpoint.class);
					Map<String, Object> result = endpoint.appOverview();
					assertThat(result).containsKey("activeProfiles");
				});
	}

	static class TestConfig {
		// Test configuration class that provides required beans
	}

}
