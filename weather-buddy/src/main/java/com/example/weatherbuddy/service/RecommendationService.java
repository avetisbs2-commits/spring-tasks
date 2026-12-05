package com.example.weatherbuddy.service;

import com.example.weatherbuddy.dto.CurrentWeather;
import com.example.weatherbuddy.exception.TaskNotImplementedException;
import org.springframework.stereotype.Component;

/**
 * Our own application logic: a short tip based on the current weather.
 * These are simple classroom rules, not real weather advice.
 */
@Component
public class RecommendationService {

    public static final String UMBRELLA = "Take an umbrella.";
    public static final String JACKET = "Wear a jacket.";
    public static final String NOTHING_SPECIAL = "No umbrella or jacket needed.";

    public String recommend(CurrentWeather weather) {
        // TODO 4: Recommendation.
        // Check the rules in this order and return the first that matches:
        // 1. precipitation > 0 mm        -> UMBRELLA
        // 2. temperature < 10 °C         -> JACKET   (exactly 10 °C is not < 10)
        // 3. otherwise                   -> NOTHING_SPECIAL
        throw new TaskNotImplementedException(4, "recommendation");
    }
}
