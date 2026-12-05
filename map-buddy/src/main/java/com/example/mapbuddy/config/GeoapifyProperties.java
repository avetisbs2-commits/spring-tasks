package com.example.mapbuddy.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * Backend settings for the Geoapify API (prefix "map-buddy.geoapify").
 *
 *   base-url         - Geoapify server. Tests replace it with a local fake server.
 *   api-key          - BACKEND key from the environment variable GEOAPIFY_API_KEY.
 *                      It may be empty: the app still starts, and the tests do not need it.
 *   connect-timeout  - how long to wait for the connection
 *   read-timeout     - how long to wait for the answer
 *
 * The backend key is a secret. It must never go to HTML, JavaScript,
 * our JSON responses, exception messages, or logs.
 * That is why toString() hides it.
 *
 * PROVIDED CODE - students do not need to change it.
 */
@Validated
@ConfigurationProperties(prefix = "map-buddy.geoapify")
public record GeoapifyProperties(
        @NotBlank String baseUrl,
        String apiKey,
        @NotNull Duration connectTimeout,
        @NotNull Duration readTimeout) {

    public boolean hasApiKey() {
        return apiKey != null && !apiKey.isBlank();
    }

    @Override
    public String toString() {
        return "GeoapifyProperties[baseUrl=" + baseUrl
                + ", apiKey=" + (hasApiKey() ? "***" : "<not set>")
                + ", connectTimeout=" + connectTimeout
                + ", readTimeout=" + readTimeout + "]";
    }
}
