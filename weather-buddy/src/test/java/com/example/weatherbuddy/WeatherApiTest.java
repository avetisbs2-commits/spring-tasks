package com.example.weatherbuddy;

import com.example.weatherbuddy.support.FakeProviderTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static com.example.weatherbuddy.support.FakeOpenMeteoServer.fixture;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * STUDENT TASKS - the whole flow through the REST API with the fake provider.
 * Each test name says which TODOs it needs.
 */
class WeatherApiTest extends FakeProviderTest {

    @Test
    @DisplayName("TODO 1-4: GET /api/weather returns values, units, time, condition and tip")
    void currentWeather() throws Exception {
        provider.respondWithFixture("/v1/forecast", "forecast-yerevan.json");

        mockMvc.perform(get("/api/weather").param("latitude", "40.18").param("longitude", "44.51"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.current.temperature").value(3.8))
                .andExpect(jsonPath("$.current.temperatureUnit").value("°C"))
                .andExpect(jsonPath("$.current.precipitation").value(0.4))
                .andExpect(jsonPath("$.current.windSpeed").value(12.6))
                .andExpect(jsonPath("$.current.windSpeedUnit").value("km/h"))
                .andExpect(jsonPath("$.current.observedAt").value("2026-12-05T12:15:00+04:00"))
                .andExpect(jsonPath("$.current.timezone").value("Asia/Yerevan"))
                .andExpect(jsonPath("$.condition").value("Slight rain"))
                .andExpect(jsonPath("$.recommendation").value("Take an umbrella."));
    }

    @Test
    @DisplayName("TODO 1-2: missing provider data gives 502")
    void missingProviderData() throws Exception {
        provider.respondWithFixture("/v1/forecast", "forecast-missing-current.json");

        mockMvc.perform(get("/api/weather").param("latitude", "40.18").param("longitude", "44.51"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.status").value(502));
    }

    @Test
    @DisplayName("TODO 1+5: provider error answer (400) gives 502")
    void weatherProviderError() throws Exception {
        provider.respond("/v1/forecast", 400, fixture("provider-error-400.json"));

        mockMvc.perform(get("/api/weather").param("latitude", "40.18").param("longitude", "44.51"))
                .andExpect(status().isBadGateway());
    }

    @Test
    @DisplayName("TODO 1+5: weather timeout gives 504")
    void weatherTimeout() throws Exception {
        provider.respondSlowly("/v1/forecast", "forecast-yerevan.json", Duration.ofMillis(1500));

        mockMvc.perform(get("/api/weather").param("latitude", "40.18").param("longitude", "44.51"))
                .andExpect(status().isGatewayTimeout())
                .andExpect(jsonPath("$.status").value(504));
    }

    @Test
    @DisplayName("TODO 5: city search timeout gives 504")
    void searchTimeout() throws Exception {
        provider.respondSlowly("/v1/search", "geocoding-yerevan.json", Duration.ofMillis(1500));

        mockMvc.perform(get("/api/locations").param("name", "Yerevan"))
                .andExpect(status().isGatewayTimeout());
    }

    @Test
    @DisplayName("TODO 5: city search server error (500) gives 502")
    void searchServerError() throws Exception {
        provider.respond("/v1/search", 500, "{\"error\":true,\"reason\":\"Internal error\"}");

        mockMvc.perform(get("/api/locations").param("name", "Yerevan"))
                .andExpect(status().isBadGateway());
    }

    @Test
    @DisplayName("TODO 5: city search with broken JSON gives 502")
    void searchBrokenJson() throws Exception {
        provider.respond("/v1/search", 200, "{\"results\": [ this is not JSON");

        mockMvc.perform(get("/api/locations").param("name", "Yerevan"))
                .andExpect(status().isBadGateway());
    }
}
