package com.example.weatherbuddy.service;

import com.example.weatherbuddy.client.GeocodingClient;
import com.example.weatherbuddy.dto.LocationDto;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * City search used by both the REST API and the HTML page.
 *
 * PROVIDED CODE - students do not need to change it.
 */
@Service
public class LocationService {

    private final GeocodingClient geocodingClient;
    private final LocationMapper locationMapper;

    public LocationService(GeocodingClient geocodingClient, LocationMapper locationMapper) {
        this.geocodingClient = geocodingClient;
        this.locationMapper = locationMapper;
    }

    public List<LocationDto> search(String name) {
        return locationMapper.toLocations(geocodingClient.search(name.strip()));
    }
}
