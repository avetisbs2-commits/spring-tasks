package com.example.weatherbuddy.dto;

/**
 * What GET /api/weather returns and what the weather page shows:
 * provider data plus our own application logic (condition text and recommendation).
 *
 * PROVIDED CODE - students do not need to change it.
 */
public record WeatherReport(
        CurrentWeather current,
        String condition,
        String recommendation) {
}
