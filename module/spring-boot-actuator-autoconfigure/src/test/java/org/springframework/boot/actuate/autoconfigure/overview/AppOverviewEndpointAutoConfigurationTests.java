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

import java.util.Properties;

import org.junit.jupiter.api.Test;

import org.springframework.boot.actuate.overview.AppOverviewEndpoint;
import org.springframework.boot.actuate.overview.AppOverviewEndpoint.AppOverviewDescriptor;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.info.BuildProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link AppOverviewEndpointAutoConfiguration}.
 *
 * @author Spring Boot Team
 */
class AppOverviewEndpointAutoConfigurationTests {

	private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
		.withConfiguration(AutoConfigurations.of(AppOverviewEndpointAutoConfiguration.class));

	@Test
	void runShouldHaveEndpointBean() {
		this.contextRunner.run((context) -> assertThat(context).hasSingleBean(AppOverviewEndpoint.class));
	}

	@Test
	void runWhenEnabledPropertyIsFalseShouldNotHaveEndpointBean() {
		this.contextRunner.withPropertyValues("management.endpoint.app-overview.enabled=false")
			.run((context) -> assertThat(context).doesNotHaveBean(AppOverviewEndpoint.class));
	}

	@Test
	void runWithBuildPropertiesShouldIncludeApplicationInfo() {
		this.contextRunner.withUserConfiguration(BuildPropertiesConfiguration.class).run((context) -> {
			assertThat(context).hasSingleBean(AppOverviewEndpoint.class);
			AppOverviewEndpoint endpoint = context.getBean(AppOverviewEndpoint.class);
			AppOverviewDescriptor descriptor = endpoint.appOverview();
			assertThat(descriptor.application()).isNotNull();
			assertThat(descriptor.application().get("name")).isEqualTo("test-app");
			assertThat(descriptor.application().get("version")).isEqualTo("1.0.0");
		});
	}

	@Test
	void runWithHealthComponentShouldIncludeHealthInfo() {
		this.contextRunner.withUserConfiguration(HealthConfiguration.class).run((context) -> {
			assertThat(context).hasSingleBean(AppOverviewEndpoint.class);
			AppOverviewEndpoint endpoint = context.getBean(AppOverviewEndpoint.class);
			AppOverviewDescriptor descriptor = endpoint.appOverview();
			assertThat(descriptor.health()).isNotNull();
			assertThat(descriptor.health().get("status")).isEqualTo("UP");
		});
	}

	@Test
	void runWithShowApplicationFalseShouldNotIncludeApplicationInfo() {
		this.contextRunner.withUserConfiguration(BuildPropertiesConfiguration.class)
			.withPropertyValues("management.endpoint.app-overview.show-application=false")
			.run((context) -> {
				AppOverviewEndpoint endpoint = context.getBean(AppOverviewEndpoint.class);
				AppOverviewDescriptor descriptor = endpoint.appOverview();
				assertThat(descriptor.application()).isNull();
			});
	}

	@Test
	void runWithShowProfilesFalseShouldNotIncludeProfiles() {
		this.contextRunner.withPropertyValues("management.endpoint.app-overview.show-profiles=false")
			.run((context) -> {
				AppOverviewEndpoint endpoint = context.getBean(AppOverviewEndpoint.class);
				AppOverviewDescriptor descriptor = endpoint.appOverview();
				assertThat(descriptor.profiles()).isNull();
			});
	}

	@Configuration(proxyBeanMethods = false)
	static class BuildPropertiesConfiguration {

		@Bean
		BuildProperties buildProperties() {
			Properties properties = new Properties();
			properties.setProperty("name", "test-app");
			properties.setProperty("version", "1.0.0");
			return new BuildProperties(properties);
		}

	}

	@Configuration(proxyBeanMethods = false)
	static class HealthConfiguration {

		@Bean
		Health health() {
			return Health.up().build();
		}

	}

}
