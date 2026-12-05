package com.example.weatherbuddy.service;

import com.example.weatherbuddy.client.WeatherClient;
import com.example.weatherbuddy.dto.CurrentWeather;
import com.example.weatherbuddy.dto.WeatherReport;
import com.example.weatherbuddy.dto.provider.ForecastResponse;
import org.springframework.stereotype.Service;

/**
 * Current weather used by both the REST API and the HTML page.
 * It combines provider data (TODO 1 and 2) with our own logic (TODO 3 and 4).
 *
 * PROVIDED CODE - students do not need to change it.
 */
@Service
public class WeatherService {

    private final WeatherClient weatherClient;
    private final WeatherMapper weatherMapper;
    private final WeatherCodeDescriber weatherCodeDescriber;
    private final RecommendationService recommendationService;

    public WeatherService(WeatherClient weatherClient,
                          WeatherMapper weatherMapper,
                          WeatherCodeDescriber weatherCodeDescriber,
                          RecommendationService recommendationService) {
        this.weatherClient = weatherClient;
        this.weatherMapper = weatherMapper;
        this.weatherCodeDescriber = weatherCodeDescriber;
        this.recommendationService = recommendationService;
    }

    public WeatherReport currentWeather(double latitude, double longitude) {
        ForecastResponse response = weatherClient.currentWeather(latitude, longitude);   // TODO 1
        CurrentWeather current = weatherMapper.toCurrentWeather(response);                // TODO 2
        String condition = weatherCodeDescriber.describe(current.weatherCode());         // TODO 3
        String recommendation = recommendationService.recommend(current);                // TODO 4
        return new WeatherReport(current, condition, recommendation);
    }
}
