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

package org.springframework.boot.actuate.endpoint;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;

import org.springframework.boot.actuate.autoconfigure.endpoint.AppOverviewEndpointProperties;
import org.springframework.boot.actuate.endpoint.annotation.Endpoint;
import org.springframework.boot.actuate.endpoint.annotation.ReadOperation;
import org.springframework.boot.actuate.info.InfoEndpoint;
import org.springframework.boot.health.actuate.endpoint.HealthEndpoint;
import org.springframework.boot.health.actuate.endpoint.HealthEndpoint.HealthDescriptor;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;

/**
 * {@link Endpoint @Endpoint} to expose application overview information.
 *
 * @author Huang Hu
 * @since 3.3.0
 */
@Endpoint(id = "appOverview")
public class AppOverviewEndpoint {

    private final ConfigurableApplicationContext applicationContext;
    private final InfoEndpoint infoEndpoint;
    private final HealthEndpoint healthEndpoint;
    private final AppOverviewEndpointProperties properties;
    private final Instant startupTime;

    /**
     * Create a new {@link AppOverviewEndpoint} instance.
     * @param applicationContext the application context
     * @param infoEndpoint the info endpoint
     * @param healthEndpoint the health endpoint
     */
    public AppOverviewEndpoint(ConfigurableApplicationContext applicationContext, InfoEndpoint infoEndpoint,
            HealthEndpoint healthEndpoint, AppOverviewEndpointProperties properties) {
        this.applicationContext = applicationContext;
        this.infoEndpoint = infoEndpoint;
        this.healthEndpoint = healthEndpoint;
        this.properties = properties;
        this.startupTime = Instant.now();
    }

    @ReadOperation
    public Map<String, Object> overview() {
        Map<String, Object> result = new HashMap<>();

        // 应用信息
        Map<String, Object> info = this.infoEndpoint.info();
        if (info.containsKey("app")) {
            Map<String, Object> appInfo = (Map<String, Object>) info.get("app");
            Map<String, Object> filteredAppInfo = new HashMap<>();
            if (appInfo.containsKey("name")) {
                filteredAppInfo.put("name", appInfo.get("name"));
            }
            if (this.properties.isShowVersion() && appInfo.containsKey("version")) {
                filteredAppInfo.put("version", appInfo.get("version"));
            }
            result.put("application", filteredAppInfo);
        }

        // 健康状态
        HealthDescriptor health = this.healthEndpoint.health();
        result.put("health", health);

        // 激活的Profiles
        if (this.properties.isShowProfiles()) {
            Environment environment = this.applicationContext.getEnvironment();
            String[] activeProfiles = environment.getActiveProfiles();
            result.put("activeProfiles", activeProfiles);
        }

        // 启动时间和运行时长
        long startupTimeMillis = this.startupTime.toEpochMilli();
        LocalDateTime startupDateTime = LocalDateTime.ofInstant(new java.util.Date(startupTimeMillis).toInstant(), ZoneId.systemDefault());
        result.put("startupTime", startupDateTime);

        Duration uptime = Duration.ofMillis(System.currentTimeMillis() - startupTimeMillis);
        result.put("uptime", uptime);

        return result;
    }



}
