package com.example.weatherbuddy.service;

import com.example.weatherbuddy.dto.CurrentWeather;
import org.springframework.stereotype.Component;

/** Simple classroom rules for a short tip based on current weather. */
@Component
public class RecommendationService {

    public static final String UMBRELLA = "Take an umbrella.";
    public static final String JACKET = "Wear a jacket.";
    public static final String NOTHING_SPECIAL = "No umbrella or jacket needed.";

    public String recommend(CurrentWeather weather) {
        if (weather.precipitation() > 0) {
            return UMBRELLA;
        }
        if (weather.temperature() < 10) {
            return JACKET;
        }
        return NOTHING_SPECIAL;
    }
}
