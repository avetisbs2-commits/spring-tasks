package com.example.weatherbuddy.service;

import com.example.weatherbuddy.dto.LocationDto;
import com.example.weatherbuddy.dto.provider.GeocodingResponse;
import com.example.weatherbuddy.dto.provider.GeocodingResult;
import com.example.weatherbuddy.exception.ProviderDataException;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * REFERENCE MAPPING - complete. Read it before you write WeatherMapper (TODO 2).
 *
 * Provider DTO (GeocodingResponse) -> application DTO (LocationDto).
 * - No "results" field means "no matching city": return an empty list.
 * - A place without name, latitude or longitude is broken provider data:
 *   throw ProviderDataException (502). We do not guess coordinates.
 * - admin1 (region) is optional, so null is allowed.
 *
 * PROVIDED CODE - students do not need to change it.
 */
@Component
public class LocationMapper {

    public List<LocationDto> toLocations(GeocodingResponse response) {
        if (response == null || response.results() == null) {
            return List.of();
        }
        return response.results().stream()
                .map(this::toLocation)
                .toList();
    }

    private LocationDto toLocation(GeocodingResult result) {
        if (result.name() == null || result.latitude() == null || result.longitude() == null) {
            throw new ProviderDataException("Open-Meteo city search returned a place without name or coordinates");
        }
        return new LocationDto(
                result.name(),
                result.admin1(),
                result.country(),
                result.latitude(),
                result.longitude(),
                result.timezone());
    }
}
