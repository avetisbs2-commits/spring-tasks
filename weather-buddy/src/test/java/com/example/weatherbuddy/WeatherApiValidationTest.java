package com.example.weatherbuddy;

import com.example.weatherbuddy.support.FakeProviderTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** REFERENCE TESTS - green from the start. Bad coordinates never reach the provider. */
class WeatherApiValidationTest extends FakeProviderTest {

    @Test
    @DisplayName("Reference: latitude out of range gives 400")
    void latitudeOutOfRange() throws Exception {
        mockMvc.perform(get("/api/weather").param("latitude", "999").param("longitude", "44.51"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Latitude must be between -90 and 90"));
        assertThat(provider.requests()).isEmpty();
    }

    @Test
    @DisplayName("Reference: missing or non-numeric coordinates give 400")
    void missingOrWrongCoordinates() throws Exception {
        mockMvc.perform(get("/api/weather").param("latitude", "40.18"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/weather").param("latitude", "abc").param("longitude", "44.51"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/weather").param("latitude", "40.18").param("longitude", "-181"))
                .andExpect(status().isBadRequest());
        assertThat(provider.requests()).isEmpty();
    }
}
