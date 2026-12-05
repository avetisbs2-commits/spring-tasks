package com.example.weatherbuddy.dto;

/**
 * A place that our application shows to the user (application DTO).
 * region is the provider's "admin1" and may be null.
 *
 * PROVIDED CODE - students do not need to change it.
 */
public record LocationDto(
        String name,
        String region,
        String country,
        double latitude,
        double longitude,
        String timezone) {
}
