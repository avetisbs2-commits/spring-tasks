package com.example.weatherbuddy.dto.provider;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * JSON from Open-Meteo GET /v1/forecast with "current=..." (provider DTO).
 *
 * Wrapper types (Double, Integer) are used on purpose: a missing JSON field becomes null,
 * so the mapping code can notice it instead of using a silent 0.
 *
 * PROVIDED CODE - students do not need to change it.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ForecastResponse(
        Double latitude,
        Double longitude,
        String timezone,
        @JsonProperty("timezone_abbreviation") String timezoneAbbreviation,
        @JsonProperty("utc_offset_seconds") Integer utcOffsetSeconds,
        @JsonProperty("current_units") CurrentUnits currentUnits,
        Current current) {

    /** The current values. "time" is local time without an offset, for example "2026-12-05T12:15". */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Current(
            String time,
            Integer interval,
            @JsonProperty("temperature_2m") Double temperature2m,
            Double precipitation,
            @JsonProperty("weather_code") Integer weatherCode,
            @JsonProperty("wind_speed_10m") Double windSpeed10m) {
    }

    /** The unit of each current value, for example "°C", "mm", "km/h". */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CurrentUnits(
            @JsonProperty("temperature_2m") String temperature2m,
            String precipitation,
            @JsonProperty("wind_speed_10m") String windSpeed10m) {
    }
}
