package com.example.mapbuddy.service;

import com.example.mapbuddy.client.GeocodingClient;
import com.example.mapbuddy.dto.Location;
import com.example.mapbuddy.dto.ReverseResponse;
import com.example.mapbuddy.dto.SearchResponse;
import com.example.mapbuddy.exception.ProviderException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Business logic around the GeocodingClient. Used by AddressApiController.
 *
 * PROVIDED CODE - students do not need to change it.
 */
@Service
public class AddressService {

    /** How many matches the list on the page shows. */
    public static final int SEARCH_LIMIT = 5;

    public static final String NO_MATCHES = "No addresses found. Check the spelling or add the city name.";
    public static final String NO_ADDRESS = "No address found";

    private final GeocodingClient geocodingClient;

    public AddressService(GeocodingClient geocodingClient) {
        this.geocodingClient = geocodingClient;
    }

    public SearchResponse search(String text) {
        String query = text.strip();
        List<Location> results = geocodingClient.search(query, SEARCH_LIMIT);
        if (results == null) {
            throw new ProviderException("Address search returned no list");
        }
        List<Location> limited = results.stream().limit(SEARCH_LIMIT).toList();
        return new SearchResponse(query, limited, limited.isEmpty() ? NO_MATCHES : null);
    }

    public ReverseResponse reverse(double latitude, double longitude) {
        Optional<Location> location = geocodingClient.reverse(latitude, longitude);
        if (location == null) {
            throw new ProviderException("Reverse geocoding returned no result object");
        }
        return location
                .map(found -> new ReverseResponse(latitude, longitude, true, found, null))
                .orElseGet(() -> new ReverseResponse(latitude, longitude, false, null, NO_ADDRESS));
    }
}
