package com.example.weatherbuddy.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * Settings from application.properties (prefix "weather-buddy.open-meteo").
 * Tests override the base URLs, so they never call the real internet.
 *
 * PROVIDED CODE - students do not need to change it.
 */
@Validated
@ConfigurationProperties(prefix = "weather-buddy.open-meteo")
public record OpenMeteoProperties(
        @NotBlank String geocodingBaseUrl,
        @NotBlank String weatherBaseUrl,
        @NotNull Duration connectTimeout,
        @NotNull Duration readTimeout) {
}
