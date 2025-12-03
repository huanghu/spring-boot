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

import java.lang.management.ManagementFactory;
import java.time.Instant;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;
import org.springframework.boot.actuate.endpoint.annotation.Endpoint;
import org.springframework.boot.actuate.endpoint.annotation.ReadOperation;
import java.util.function.Supplier;
import org.springframework.boot.info.BuildProperties;
import org.springframework.core.env.Environment;

/**
 * {@link Endpoint @Endpoint} to expose application overview information.
 *
 * @author Spring Boot Team
 * @since 3.5.0
 */
@Endpoint(id = "appOverview")
public class AppOverviewEndpoint {

	private final Environment environment;

	private final @Nullable BuildProperties buildProperties;

	private final @Nullable Supplier<Map<String, Object>> healthInfoSupplier;

	private final long startTime;

	private final boolean showApplication;

	private final boolean showProfiles;

	/**
	 * Create a new {@link AppOverviewEndpoint} instance.
	 * 
	 * @param environment         the environment
	 * @param buildProperties     the build properties (may be null)
	 * @param healthInfoSupplier  supplier for health info (may be null)
	 * @param showApplication     whether to show application info
	 * @param showProfiles        whether to show profiles
	 */
	public AppOverviewEndpoint(Environment environment, @Nullable BuildProperties buildProperties,
			@Nullable Supplier<Map<String, Object>> healthInfoSupplier, boolean showApplication, boolean showProfiles) {
		this.environment = environment;
		this.buildProperties = buildProperties;
		this.healthInfoSupplier = healthInfoSupplier;
		this.startTime = ManagementFactory.getRuntimeMXBean().getStartTime();
		this.showApplication = showApplication;
		this.showProfiles = showProfiles;
	}

	/**
	 * Return the application overview.
	 * 
	 * @return the application overview
	 */
	@ReadOperation
	public AppOverviewDescriptor appOverview() {
		Map<String, Object> application = this.showApplication ? getApplicationInfo() : null;
		List<String> profiles = this.showProfiles ? getProfileInfo() : null;
		return new AppOverviewDescriptor(application, getStartupInfo(), profiles, getHealthInfo());
	}

	private Map<String, Object> getApplicationInfo() {
		Map<String, Object> info = new LinkedHashMap<>();
		if (this.buildProperties != null) {
			String name = this.buildProperties.getName();
			if (name != null) {
				info.put("name", name);
			}
			String version = this.buildProperties.getVersion();
			if (version != null) {
				info.put("version", version);
			}
		}
		return info;
	}

	private Map<String, Object> getStartupInfo() {
		Map<String, Object> info = new LinkedHashMap<>();
		info.put("startTime", Instant.ofEpochMilli(this.startTime));
		long uptime = ManagementFactory.getRuntimeMXBean().getUptime();
		info.put("uptime", uptime);
		return info;
	}

	private List<String> getProfileInfo() {
		return Arrays.asList(this.environment.getActiveProfiles());
	}

	private Map<String, Object> getHealthInfo() {
		if (this.healthInfoSupplier != null) {
			return this.healthInfoSupplier.get();
		}
		Map<String, Object> info = new LinkedHashMap<>();
		info.put("status", "UNKNOWN");
		return info;
	}

	/**
	 * Description of an application's overview.
	 *
	 * @param application the application info (may be null if disabled)
	 * @param startup     the startup info
	 * @param profiles    the active profiles (may be null if disabled)
	 * @param health      the health info
	 */
	public record AppOverviewDescriptor(@Nullable Map<String, Object> application, Map<String, Object> startup,
			@Nullable List<String> profiles, Map<String, Object> health) {
	}

}
