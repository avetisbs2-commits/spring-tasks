package com.example.weatherbuddy;

import com.example.weatherbuddy.client.WeatherClient;
import com.example.weatherbuddy.dto.provider.ForecastResponse;
import com.example.weatherbuddy.support.FakeOpenMeteoServer.RecordedRequest;
import com.example.weatherbuddy.support.FakeProviderTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

/** STUDENT TASK - TODO 1. Red until WeatherClient.currentWeather(...) is written. */
class WeatherClientTest extends FakeProviderTest {

    @Autowired
    WeatherClient weatherClient;

    @Test
    @DisplayName("TODO 1: weather request uses the coordinates and the documented parameters")
    void sendsCoordinatesAndCurrentFields() {
        provider.respondWithFixture("/v1/forecast", "forecast-yerevan.json");

        weatherClient.currentWeather(40.18, 44.51);

        RecordedRequest request = provider.onlyRequest();
        assertThat(request.path()).isEqualTo("/v1/forecast");
        assertThat(request.query())
                .containsEntry("latitude", "40.18")
                .containsEntry("longitude", "44.51")
                .containsEntry("current", "temperature_2m,precipitation,weather_code,wind_speed_10m")
                .containsEntry("timezone", "auto")
                .containsEntry("temperature_unit", "celsius")
                .containsEntry("wind_speed_unit", "kmh")
                .containsEntry("precipitation_unit", "mm");
    }

    @Test
    @DisplayName("TODO 1: weather JSON is read into ForecastResponse")
    void readsForecastJson() {
        provider.respondWithFixture("/v1/forecast", "forecast-yerevan.json");

        ForecastResponse response = weatherClient.currentWeather(40.18, 44.51);

        assertThat(response.timezone()).isEqualTo("Asia/Yerevan");
        assertThat(response.utcOffsetSeconds()).isEqualTo(14400);
        assertThat(response.current().time()).isEqualTo("2026-12-05T12:15");
        assertThat(response.current().temperature2m()).isEqualTo(3.8);
        assertThat(response.current().weatherCode()).isEqualTo(61);
        assertThat(response.currentUnits().windSpeed10m()).isEqualTo("km/h");
    }
}
