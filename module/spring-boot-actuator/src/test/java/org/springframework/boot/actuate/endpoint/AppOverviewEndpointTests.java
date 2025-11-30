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

import org.junit.jupiter.api.Test;
import org.springframework.boot.actuate.info.InfoEndpoint;
import org.springframework.boot.actuate.health.actuate.endpoint.HealthEndpoint;
import org.springframework.boot.actuate.autoconfigure.endpoint.AppOverviewEndpointProperties;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.Environment;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Tests for {@link AppOverviewEndpoint}.
 *
 * @author Huang Hu
 */
class AppOverviewEndpointTests {

    @Test
    void overview() {
        // 创建模拟的依赖
        ConfigurableApplicationContext applicationContext = mock(ConfigurableApplicationContext.class);
        InfoEndpoint infoEndpoint = mock(InfoEndpoint.class);
        HealthEndpoint healthEndpoint = mock(HealthEndpoint.class);
        AppOverviewEndpointProperties properties = new AppOverviewEndpointProperties();

        // 配置模拟的返回值
        Environment environment = mock(Environment.class);
        when(environment.getActiveProfiles()).thenReturn(new String[] { "dev", "test" });
        when(applicationContext.getEnvironment()).thenReturn(environment);
        when(applicationContext.getStartupDate()).thenReturn(System.currentTimeMillis() - 10000);

        Map<String, Object> info = Collections.singletonMap("app", Collections.singletonMap("name", "test-app"));
        when(infoEndpoint.info()).thenReturn(info);

        // 创建端点实例并调用方法
        AppOverviewEndpoint endpoint = new AppOverviewEndpoint(applicationContext, infoEndpoint, healthEndpoint, properties);
        Map<String, Object> result = endpoint.overview();

        // 验证结果
        assertThat(result).containsKey("application");
        assertThat(result).containsKey("health");
        assertThat(result).containsKey("activeProfiles");
        assertThat(result).containsKey("startupTime");
        assertThat(result).containsKey("uptime");

        Map<String, Object> application = (Map<String, Object>) result.get("application");
        assertThat(application).containsEntry("name", "test-app");

        String[] activeProfiles = (String[]) result.get("activeProfiles");
        assertThat(activeProfiles).isEqualTo(new String[] { "dev", "test" });
    }

    @Test
    void overviewWithShowVersionDisabled() {
        // 创建模拟的依赖
        ConfigurableApplicationContext applicationContext = mock(ConfigurableApplicationContext.class);
        InfoEndpoint infoEndpoint = mock(InfoEndpoint.class);
        HealthEndpoint healthEndpoint = mock(HealthEndpoint.class);
        AppOverviewEndpointProperties properties = new AppOverviewEndpointProperties();
        properties.setShowVersion(false);

        // 配置模拟的返回值
        Environment environment = mock(Environment.class);
        when(environment.getActiveProfiles()).thenReturn(new String[] { "dev" });
        when(applicationContext.getEnvironment()).thenReturn(environment);
        when(applicationContext.getStartupDate()).thenReturn(System.currentTimeMillis() - 10000);

        Map<String, Object> appInfo = Collections.singletonMap("app", Collections.singletonMap("version", "1.0.0"));
        when(infoEndpoint.info()).thenReturn(appInfo);

        // 创建端点实例并调用方法
        AppOverviewEndpoint endpoint = new AppOverviewEndpoint(applicationContext, infoEndpoint, healthEndpoint, properties);
        Map<String, Object> result = endpoint.overview();

        // 验证结果
        Map<String, Object> application = (Map<String, Object>) result.get("application");
        assertThat(application).doesNotContainKey("version");
    }

    @Test
    void overviewWithShowProfilesDisabled() {
        // 创建模拟的依赖
        ConfigurableApplicationContext applicationContext = mock(ConfigurableApplicationContext.class);
        InfoEndpoint infoEndpoint = mock(InfoEndpoint.class);
        HealthEndpoint healthEndpoint = mock(HealthEndpoint.class);
        AppOverviewEndpointProperties properties = new AppOverviewEndpointProperties();
        properties.setShowProfiles(false);

        // 配置模拟的返回值
        Environment environment = mock(Environment.class);
        when(environment.getActiveProfiles()).thenReturn(new String[] { "dev" });
        when(applicationContext.getEnvironment()).thenReturn(environment);
        when(applicationContext.getStartupDate()).thenReturn(System.currentTimeMillis() - 10000);

        Map<String, Object> info = Collections.singletonMap("app", Collections.singletonMap("name", "test-app"));
        when(infoEndpoint.info()).thenReturn(info);

        // 创建端点实例并调用方法
        AppOverviewEndpoint endpoint = new AppOverviewEndpoint(applicationContext, infoEndpoint, healthEndpoint, properties);
        Map<String, Object> result = endpoint.overview();

        // 验证结果
        assertThat(result).doesNotContainKey("activeProfiles");
    }
}
