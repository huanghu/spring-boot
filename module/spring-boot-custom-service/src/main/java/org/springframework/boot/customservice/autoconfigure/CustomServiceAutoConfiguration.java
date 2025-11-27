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

package org.springframework.boot.customservice.autoconfigure;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * {@link EnableAutoConfiguration Auto-configuration} for Custom Service.
 *
 * @author Your Name
 * @since 4.0.0
 */
@AutoConfiguration
@ConditionalOnClass(CustomServiceClient.class)
@EnableConfigurationProperties(CustomServiceProperties.class)
@ConditionalOnProperty(prefix = "custom.service", name = "url")
public class CustomServiceAutoConfiguration {

	@Bean
	@ConditionalOnMissingBean
	CustomServiceClient customServiceClient(CustomServiceProperties properties) {
		// 这里应该根据 properties 创建并配置第三方服务的客户端实例
		// 假设的 CustomServiceClient 构造函数
		return new CustomServiceClient(properties.getUrl(), properties.getApiKey())
			.setConnectionTimeout(properties.getConnectionTimeout())
			.setReadTimeout(properties.getReadTimeout());
	}

}

/**
 * 假设的第三方服务客户端类。 在实际使用中，这个类应该来自第三方库。
 */
class CustomServiceClient {

	private final String url;

	private final String apiKey;

	private int connectionTimeout;

	private int readTimeout;

	public CustomServiceClient(String url, String apiKey) {
		this.url = url;
		this.apiKey = apiKey;
	}

	public CustomServiceClient setConnectionTimeout(int connectionTimeout) {
		this.connectionTimeout = connectionTimeout;
		return this;
	}

	public CustomServiceClient setReadTimeout(int readTimeout) {
		this.readTimeout = readTimeout;
		return this;
	}

	// 其他方法...

}