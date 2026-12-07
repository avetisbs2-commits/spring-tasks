package com.example.weatherbuddy.service;

import com.example.weatherbuddy.dto.CurrentWeather;
import com.example.weatherbuddy.dto.provider.ForecastResponse;
import com.example.weatherbuddy.exception.ProviderDataException;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/** Provider DTO (ForecastResponse) -> application DTO (CurrentWeather). */
@Component
public class WeatherMapper {

    public CurrentWeather toCurrentWeather(ForecastResponse response) {
        if (response == null || response.latitude() == null || response.longitude() == null
                || response.timezone() == null || response.timezoneAbbreviation() == null
                || response.utcOffsetSeconds() == null || response.current() == null
                || response.currentUnits() == null) {
            throw new ProviderDataException("Open-Meteo forecast is missing required data");
        }

        ForecastResponse.Current current = response.current();
        ForecastResponse.CurrentUnits units = response.currentUnits();
        if (current.time() == null || current.temperature2m() == null || current.precipitation() == null
                || current.weatherCode() == null || current.windSpeed10m() == null
                || units.temperature2m() == null || units.precipitation() == null
                || units.windSpeed10m() == null) {
            throw new ProviderDataException("Open-Meteo forecast is missing required current values or units");
        }

        final OffsetDateTime observedAt;
        try {
            observedAt = LocalDateTime.parse(current.time())
                    .atOffset(ZoneOffset.ofTotalSeconds(response.utcOffsetSeconds()));
        } catch (RuntimeException exception) {
            throw new ProviderDataException("Open-Meteo forecast returned an invalid observation time");
        }

        return new CurrentWeather(
                response.latitude(), response.longitude(), observedAt,
                response.timezone(), response.timezoneAbbreviation(),
                current.temperature2m(), units.temperature2m(),
                current.precipitation(), units.precipitation(),
                current.windSpeed10m(), units.windSpeed10m(), current.weatherCode());
    }
}
