package com.example.weatherbuddy;

import com.example.weatherbuddy.dto.CurrentWeather;
import com.example.weatherbuddy.service.RecommendationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static com.example.weatherbuddy.service.RecommendationService.JACKET;
import static com.example.weatherbuddy.service.RecommendationService.NOTHING_SPECIAL;
import static com.example.weatherbuddy.service.RecommendationService.UMBRELLA;
import static org.assertj.core.api.Assertions.assertThat;

/** STUDENT TASK - TODO 4. Red until RecommendationService.recommend(...) is written. */
class RecommendationServiceTest {

    private final RecommendationService service = new RecommendationService();

    private static CurrentWeather weather(double temperature, double precipitation) {
        return new CurrentWeather(40.18, 44.51,
                OffsetDateTime.of(2026, 12, 5, 12, 15, 0, 0, ZoneOffset.ofHours(4)),
                "Asia/Yerevan", "GMT+4",
                temperature, "°C", precipitation, "mm", 5.0, "km/h", 3);
    }

    @Test
    @DisplayName("TODO 4: any precipitation means umbrella, also when it is cold")
    void precipitationMeansUmbrella() {
        assertThat(service.recommend(weather(20, 0.1))).isEqualTo(UMBRELLA);
        assertThat(service.recommend(weather(2, 0.4))).isEqualTo(UMBRELLA);
    }

    @Test
    @DisplayName("TODO 4: dry and below 10 °C means jacket")
    void coldAndDryMeansJacket() {
        assertThat(service.recommend(weather(9.9, 0))).isEqualTo(JACKET);
        assertThat(service.recommend(weather(-5, 0))).isEqualTo(JACKET);
    }

    @Test
    @DisplayName("TODO 4: dry and 10 °C or warmer needs nothing special")
    void warmAndDry() {
        assertThat(service.recommend(weather(10, 0))).isEqualTo(NOTHING_SPECIAL);
        assertThat(service.recommend(weather(25, 0))).isEqualTo(NOTHING_SPECIAL);
    }
}
