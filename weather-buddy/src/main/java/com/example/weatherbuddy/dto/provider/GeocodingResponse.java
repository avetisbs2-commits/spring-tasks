package com.example.weatherbuddy.dto.provider;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/**
 * JSON from Open-Meteo GET /v1/search (provider DTO).
 * When nothing matches, Open-Meteo sends no "results" field, so results is null.
 *
 * Example: {"results":[{...}], "generationtime_ms":0.19}
 *
 * PROVIDED CODE - students do not need to change it.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record GeocodingResponse(List<GeocodingResult> results) {
}
