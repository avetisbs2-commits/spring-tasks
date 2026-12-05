package com.example.weatherbuddy.dto;

import java.time.OffsetDateTime;

/**
 * Current weather measurements in our application's own shape (application DTO).
 * TODO 2 creates this object from the provider's ForecastResponse.
 *
 * observedAt   the weather time with its UTC offset, for example 2026-12-05T12:15+04:00
 * timezone     the IANA name, for example "Asia/Yerevan"
 * temperature  in temperatureUnit ("°C")
 * precipitation in precipitationUnit ("mm")
 * windSpeed    in windSpeedUnit ("km/h")
 *
 * PROVIDED CODE - students do not need to change it.
 */
public record CurrentWeather(
        double latitude,
        double longitude,
        OffsetDateTime observedAt,
        String timezone,
        String timezoneAbbreviation,
        double temperature,
        String temperatureUnit,
        double precipitation,
        String precipitationUnit,
        double windSpeed,
        String windSpeedUnit,
        int weatherCode) {
}
