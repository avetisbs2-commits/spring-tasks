package com.example.weatherbuddy.dto.provider;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * One place from the geocoding response (provider DTO).
 * We read only the fields we need; unknown fields are ignored.
 * admin1 is the first-level region, for example a province or state. It can be missing.
 *
 * PROVIDED CODE - students do not need to change it.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record GeocodingResult(
        Long id,
        String name,
        Double latitude,
        Double longitude,
        String country,
        @JsonProperty("country_code") String countryCode,
        String admin1,
        String timezone) {
}
