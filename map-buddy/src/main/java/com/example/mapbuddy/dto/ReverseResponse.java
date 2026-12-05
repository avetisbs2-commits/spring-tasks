package com.example.mapbuddy.dto;

/**
 * Answer of GET /api/reverse.
 *
 *   latitude, longitude - the point the user clicked (always present)
 *   found               - false when the provider knows no address there
 *   location            - the address, or null when found is false
 *   message             - "No address found" when found is false, otherwise null
 *
 * PROVIDED CODE - students do not need to change it.
 */
public record ReverseResponse(
        double latitude,
        double longitude,
        boolean found,
        Location location,
        String message) {
}
