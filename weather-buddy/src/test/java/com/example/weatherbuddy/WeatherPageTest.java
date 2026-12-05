package com.example.weatherbuddy;

import com.example.weatherbuddy.support.FakeProviderTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/** The HTML pages. The first five tests are reference tests; the last two need the TODOs. */
class WeatherPageTest extends FakeProviderTest {

    @Test
    @DisplayName("Reference: home page has the search form and Open-Meteo attribution")
    void homePage() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(content().string(allOf(
                        containsString("action=\"/search\""),
                        containsString("Weather data by Open-Meteo.com"))));
    }

    @Test
    @DisplayName("Reference: search page lists city, region and country with a weather link")
    void searchPage() throws Exception {
        provider.respondWithFixture("/v1/search", "geocoding-yerevan.json");

        mockMvc.perform(get("/search").param("name", "Yerevan"))
                .andExpect(status().isOk())
                .andExpect(content().string(allOf(
                        containsString("Yerevan"),
                        containsString("Armenia"),
                        containsString("Barda"),
                        containsString("Azerbaijan"),
                        containsString("/weather?latitude=40.17765&amp;longitude=44.5126"))));
    }

    @Test
    @DisplayName("Reference: no matching city shows a friendly message")
    void searchPageEmpty() throws Exception {
        provider.respondWithFixture("/v1/search", "geocoding-empty.json");

        mockMvc.perform(get("/search").param("name", "Qwxzzzq"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("No city found")));
    }

    @Test
    @DisplayName("Reference: invalid input shows a friendly 400 page")
    void invalidInputPage() throws Exception {
        mockMvc.perform(get("/search").param("name", "Y"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(allOf(
                        containsString("Please check your input"),
                        containsString("City name must have 2 to 100 characters"))));
        mockMvc.perform(get("/weather").param("latitude", "abc").param("longitude", "1"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Please check your input")));
    }

    @Test
    @DisplayName("Reference: broken provider data shows a friendly 502 page")
    void brokenSearchDataPage() throws Exception {
        provider.respondWithFixture("/v1/search", "geocoding-missing-coordinates.json");

        mockMvc.perform(get("/search").param("name", "Broken"))
                .andExpect(status().isBadGateway())
                .andExpect(content().string(containsString("The weather service has a problem")));
    }

    @Test
    @DisplayName("TODO 1-4: weather page shows values, units, time zone, condition and tip")
    void weatherPage() throws Exception {
        provider.respondWithFixture("/v1/forecast", "forecast-yerevan.json");

        mockMvc.perform(get("/weather")
                        .param("latitude", "40.18").param("longitude", "44.51")
                        .param("place", "Yerevan, Yerevan, Armenia"))
                .andExpect(status().isOk())
                .andExpect(content().string(allOf(
                        containsString("Yerevan, Yerevan, Armenia"),
                        containsString("3.8 °C"),
                        containsString("0.4 mm"),
                        containsString("12.6 km/h"),
                        containsString("2026-12-05 12:15 Asia/Yerevan (GMT+4)"),
                        containsString("Slight rain"),
                        containsString("Take an umbrella."),
                        not(containsString("Not implemented yet")))));
    }

    @Test
    @DisplayName("TODO 5: provider failure shows a friendly 502 page")
    void providerFailurePage() throws Exception {
        provider.respond("/v1/search", 500, "{\"error\":true,\"reason\":\"Internal error\"}");

        mockMvc.perform(get("/search").param("name", "Yerevan"))
                .andExpect(status().isBadGateway())
                .andExpect(content().string(containsString("The weather service has a problem")));
    }
}
