package com.example.mapbuddy.dto;

/**
 * One address that our application shows (application DTO).
 * GeocodingClient returns it; our JSON API and the page use it.
 *
 *   address    - full readable address, for example "Republic Square, Yerevan, Armenia"
 *   latitude   - north/south, -90 .. 90   (Yerevan: about 40.18)
 *   longitude  - east/west, -180 .. 180   (Yerevan: about 44.51)
 *   city       - optional, null when the provider has no city (lake, mountain, sea ...)
 *   country    - optional, null when the provider has no country (ocean ...)
 *
 * Note the order: our DTO always says latitude first, then longitude.
 * Other formats do not! Check the provider and GeoJSON yourself.
 *
 * PROVIDED CODE - students do not need to change it.
 */
public record Location(
        String address,
        double latitude,
        double longitude,
        String city,
        String country) {
}
