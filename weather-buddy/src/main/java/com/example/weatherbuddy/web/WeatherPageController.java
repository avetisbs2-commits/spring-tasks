package com.example.weatherbuddy.web;

import com.example.weatherbuddy.dto.LocationDto;
import com.example.weatherbuddy.service.LocationService;
import com.example.weatherbuddy.service.WeatherService;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * The HTML pages. All of them use templates/index.html.
 *
 *   GET /                     -> search form
 *   GET /search?name=Yerevan  -> list of matching places
 *   GET /weather?latitude=..&longitude=..&place=..  -> current weather
 *
 * The browser never calls Open-Meteo itself: everything goes through our services.
 * Errors are shown by PageExceptionHandler.
 *
 * PROVIDED CODE - students do not need to change it.
 */
@Controller
public class WeatherPageController {

    private final LocationService locationService;
    private final WeatherService weatherService;

    public WeatherPageController(LocationService locationService, WeatherService weatherService) {
        this.locationService = locationService;
        this.weatherService = weatherService;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/search")
    public String search(
            @RequestParam
            @NotBlank(message = "Enter a city name")
            @Size(min = 2, max = 100, message = "City name must have 2 to 100 characters")
            String name,
            Model model) {
        List<LocationDto> locations = locationService.search(name);
        model.addAttribute("name", name);
        model.addAttribute("locations", locations);
        return "index";
    }

    @GetMapping("/weather")
    public String weather(
            @RequestParam
            @DecimalMin(value = "-90", message = "Latitude must be between -90 and 90")
            @DecimalMax(value = "90", message = "Latitude must be between -90 and 90")
            double latitude,
            @RequestParam
            @DecimalMin(value = "-180", message = "Longitude must be between -180 and 180")
            @DecimalMax(value = "180", message = "Longitude must be between -180 and 180")
            double longitude,
            @RequestParam(required = false) String place,
            Model model) {
        model.addAttribute("place", place);
        model.addAttribute("report", weatherService.currentWeather(latitude, longitude));
        return "index";
    }
}
