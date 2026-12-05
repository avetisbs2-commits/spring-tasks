package com.example.weatherbuddy.service;

import com.example.weatherbuddy.dto.CurrentWeather;
import com.example.weatherbuddy.dto.provider.ForecastResponse;
import com.example.weatherbuddy.exception.TaskNotImplementedException;
import org.springframework.stereotype.Component;

/**
 * Provider DTO (ForecastResponse) -> application DTO (CurrentWeather).
 */
@Component
public class WeatherMapper {

    public CurrentWeather toCurrentWeather(ForecastResponse response) {
        // TODO 2: Response mapping.
        // 1. If the response, "current", "current_units", "utc_offset_seconds" or any value we need
        //    (time, temperature_2m, precipitation, weather_code, wind_speed_10m and their units)
        //    is missing (null), throw new ProviderDataException("...").
        //    Never use 0 for missing weather: 0 °C is real weather.
        // 2. "current.time" is local time WITHOUT an offset, for example "2026-12-05T12:15".
        //    Build the full timestamp:
        //        LocalDateTime.parse(time)
        //            .atOffset(ZoneOffset.ofTotalSeconds(utcOffsetSeconds))
        // 3. Return new CurrentWeather(...) with latitude, longitude, the timestamp,
        //    timezone, timezone_abbreviation, the three values with their units, and weather_code.
        // Use LocationMapper as your example.
        throw new TaskNotImplementedException(2, "response mapping");
    }
}
