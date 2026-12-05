package com.example.weatherbuddy;

import com.example.weatherbuddy.support.FakeProviderTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * REFERENCE TESTS - green from the start.
 * GET /api/locations through MockMvc, with the fake provider behind it.
 */
class LocationApiTest extends FakeProviderTest {

    @Test
    @DisplayName("Reference: GET /api/locations returns our small location DTOs")
    void searchReturnsLocations() throws Exception {
        provider.respondWithFixture("/v1/search", "geocoding-yerevan.json");

        mockMvc.perform(get("/api/locations").param("name", "Yerevan"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].name").value("Yerevan"))
                .andExpect(jsonPath("$[0].region").value("Yerevan"))
                .andExpect(jsonPath("$[0].country").value("Armenia"))
                .andExpect(jsonPath("$[0].latitude").value(40.17765))
                .andExpect(jsonPath("$[0].longitude").value(44.5126))
                .andExpect(jsonPath("$[0].timezone").value("Asia/Yerevan"))
                .andExpect(jsonPath("$[0].country_code").doesNotExist())
                .andExpect(jsonPath("$[2].region").value(nullValue()));
    }

    @Test
    @DisplayName("Reference: no matching city gives 200 and an empty list")
    void noCityGivesEmptyList() throws Exception {
        provider.respondWithFixture("/v1/search", "geocoding-empty.json");

        mockMvc.perform(get("/api/locations").param("name", "Qwxzzzq"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("Reference: invalid city name gives 400 and never calls the provider")
    void invalidNameGives400() throws Exception {
        mockMvc.perform(get("/api/locations").param("name", "   "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
        mockMvc.perform(get("/api/locations").param("name", "Y"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("City name must have 2 to 100 characters"));
        mockMvc.perform(get("/api/locations"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Parameter 'name' is required"));

        assertThat(provider.requests()).isEmpty();
    }

    @Test
    @DisplayName("Reference: a place without coordinates is missing provider data (502)")
    void missingCoordinatesGive502() throws Exception {
        provider.respondWithFixture("/v1/search", "geocoding-missing-coordinates.json");

        mockMvc.perform(get("/api/locations").param("name", "Broken"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.status").value(502));
    }
}
