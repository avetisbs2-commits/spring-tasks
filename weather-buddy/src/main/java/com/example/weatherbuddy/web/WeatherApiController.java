package com.example.weatherbuddy.web;

import com.example.weatherbuddy.dto.LocationDto;
import com.example.weatherbuddy.dto.WeatherReport;
import com.example.weatherbuddy.service.LocationService;
import com.example.weatherbuddy.service.WeatherService;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * JSON API of our application. It uses the same services as the HTML page.
 *
 *   GET /api/locations?name=Yerevan
 *   GET /api/weather?latitude=40.18&longitude=44.51
 *
 * Validation errors -> 400 (see ApiExceptionHandler).
 *
 * PROVIDED CODE - students do not need to change it.
 */
@RestController
@RequestMapping("/api")
public class WeatherApiController {

    private final LocationService locationService;
    private final WeatherService weatherService;

    public WeatherApiController(LocationService locationService, WeatherService weatherService) {
        this.locationService = locationService;
        this.weatherService = weatherService;
    }

    /** No matching city -> 200 with an empty list []. */
    @GetMapping("/locations")
    public List<LocationDto> locations(
            @RequestParam
            @NotBlank(message = "Enter a city name")
            @Size(min = 2, max = 100, message = "City name must have 2 to 100 characters")
            String name) {
        return locationService.search(name);
    }

    @GetMapping("/weather")
    public WeatherReport weather(
            @RequestParam
            @DecimalMin(value = "-90", message = "Latitude must be between -90 and 90")
            @DecimalMax(value = "90", message = "Latitude must be between -90 and 90")
            double latitude,
            @RequestParam
            @DecimalMin(value = "-180", message = "Longitude must be between -180 and 180")
            @DecimalMax(value = "180", message = "Longitude must be between -180 and 180")
            double longitude) {
        return weatherService.currentWeather(latitude, longitude);
    }
}
