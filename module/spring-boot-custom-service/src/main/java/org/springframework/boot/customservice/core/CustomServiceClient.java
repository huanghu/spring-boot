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

package org.springframework.boot.customservice.core;

/**
 * A client for interacting with a custom third-party service.
 *
 * @author Your Name
 * @since 1.0.0
 */
public class CustomServiceClient {

    private final String apiKey;
    private final String baseUrl;
    private final int timeout;

    /**
     * Creates a new {@link CustomServiceClient} with the given configuration.
     *
     * @param apiKey  the API key for authenticating with the service
     * @param baseUrl the base URL of the service
     * @param timeout the timeout in milliseconds for requests to the service
     */
    public CustomServiceClient(String apiKey, String baseUrl, int timeout) {
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
        this.timeout = timeout;
    }

    /**
     * Sends a request to the custom service.
     *
     * @param request the request to send
     * @return the response from the service
     */
    public String sendRequest(String request) {
        // Simulate sending a request to the custom service
        return String.format("Response from custom service: %s (apiKey: %s, baseUrl: %s, timeout: %d)",
                request, this.apiKey, this.baseUrl, this.timeout);
    }

    /**
     * Gets the health status of the custom service.
     *
     * @return the health status
     */
    public String getHealthStatus() {
        // Simulate checking the health of the custom service
        return "Healthy";
    }
}
