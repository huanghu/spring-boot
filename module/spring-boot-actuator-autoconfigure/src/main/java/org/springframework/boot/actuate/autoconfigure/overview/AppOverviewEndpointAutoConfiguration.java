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

import java.util.LinkedHashMap;
import java.util.Map;

import org.jspecify.annotations.Nullable;
import org.springframework.boot.actuate.autoconfigure.endpoint.condition.ConditionalOnAvailableEndpoint;
import org.springframework.boot.actuate.autoconfigure.health.HealthEndpointAutoConfiguration;
import org.springframework.boot.actuate.autoconfigure.info.InfoContributorAutoConfiguration;
import org.springframework.boot.actuate.overview.AppOverviewEndpoint;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.info.BuildProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;

/**
 * {@link EnableAutoConfiguration Auto-configuration} for
 * {@link AppOverviewEndpoint}.
 *
 * @author Spring Boot Team
 * @since 3.5.0
 */
@AutoConfiguration(after = { InfoContributorAutoConfiguration.class, HealthEndpointAutoConfiguration.class })
@ConditionalOnAvailableEndpoint(endpoint = AppOverviewEndpoint.class)
@EnableConfigurationProperties(AppOverviewEndpointProperties.class)
public class AppOverviewEndpointAutoConfiguration {

	@Bean
	@ConditionalOnMissingBean
	public AppOverviewEndpoint appOverviewEndpoint(Environment environment,
			@Nullable BuildProperties buildProperties, @Nullable Health health,
			AppOverviewEndpointProperties properties) {
		return new AppOverviewEndpoint(environment, buildProperties,
				(health != null) ? () -> {
					Map<String, Object> info = new LinkedHashMap<>();
					info.put("status", health.getStatus().getCode());
					return info;
				} : null,
				properties.isShowApplication(), properties.isShowProfiles());
	}

}
