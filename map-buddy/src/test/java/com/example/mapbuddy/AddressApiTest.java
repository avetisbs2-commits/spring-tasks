package com.example.mapbuddy;

import com.example.mapbuddy.client.GeocodingClient;
import com.example.mapbuddy.dto.Location;
import com.example.mapbuddy.exception.ProviderException;
import com.example.mapbuddy.exception.ProviderTimeoutException;
import com.example.mapbuddy.exception.TaskNotImplementedException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * REFERENCE TESTS - green from the start.
 * Our JSON API, services, validation, and error handlers with a MOCKED GeocodingClient.
 * They show what the application does with the results and exceptions of your client.
 */
@SpringBootTest
@AutoConfigureMockMvc
class AddressApiTest {

    private static final Location REPUBLIC_SQUARE =
            new Location("Republic Square, Yerevan 0010, Armenia", 40.1777, 44.5126, "Yerevan", "Armenia");
    private static final Location LAKE_SEVAN =
            new Location("Lake Sevan, Gegharkunik Province, Armenia", 40.3833, 45.2897, null, "Armenia");

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    GeocodingClient geocodingClient;

    @Test
    @DisplayName("Reference: search returns the client's locations with latitude and longitude")
    void searchReturnsLocations() throws Exception {
        when(geocodingClient.search("Republic Square", 5)).thenReturn(List.of(REPUBLIC_SQUARE, LAKE_SEVAN));

        mockMvc.perform(get("/api/search").param("text", "  Republic Square  "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.query").value("Republic Square"))
                .andExpect(jsonPath("$.results", hasSize(2)))
                .andExpect(jsonPath("$.results[0].address").value("Republic Square, Yerevan 0010, Armenia"))
                .andExpect(jsonPath("$.results[0].latitude").value(40.1777))
                .andExpect(jsonPath("$.results[0].longitude").value(44.5126))
                .andExpect(jsonPath("$.results[0].city").value("Yerevan"))
                .andExpect(jsonPath("$.results[0].country").value("Armenia"))
                .andExpect(jsonPath("$.results[1].city").value(nullValue()))
                .andExpect(jsonPath("$.message").value(nullValue()));

        verify(geocodingClient).search("Republic Square", 5);
    }

    @Test
    @DisplayName("Reference: no match is 200 with an empty list and a friendly message")
    void searchWithoutMatches() throws Exception {
        when(geocodingClient.search(anyString(), anyInt())).thenReturn(List.of());

        mockMvc.perform(get("/api/search").param("text", "Qwxzzzq"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.results", hasSize(0)))
                .andExpect(jsonPath("$.message").value(containsString("No addresses found")));
    }

    @Test
    @DisplayName("Reference: invalid or missing search text is 400 and the client is not called")
    void invalidSearch() throws Exception {
        mockMvc.perform(get("/api/search").param("text", " "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid request"));
        mockMvc.perform(get("/api/search").param("text", "Y"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(containsString("2 to 200 characters")));
        mockMvc.perform(get("/api/search"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Parameter 'text' is required"));

        verifyNoInteractions(geocodingClient);
    }

    @Test
    @DisplayName("Reference: reverse lookup returns the clicked point and its address")
    void reverseFound() throws Exception {
        Location abovyan = new Location("Abovyan Street 1, Yerevan 0001, Armenia", 40.18112, 44.51359, "Yerevan", "Armenia");
        when(geocodingClient.reverse(40.1811, 44.5136)).thenReturn(Optional.of(abovyan));

        mockMvc.perform(get("/api/reverse").param("latitude", "40.1811").param("longitude", "44.5136"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.latitude").value(40.1811))
                .andExpect(jsonPath("$.longitude").value(44.5136))
                .andExpect(jsonPath("$.found").value(true))
                .andExpect(jsonPath("$.location.address").value("Abovyan Street 1, Yerevan 0001, Armenia"))
                .andExpect(jsonPath("$.message").value(nullValue()));
    }

    @Test
    @DisplayName("Reference: no address at the point is 200 with \"No address found\"")
    void reverseNotFound() throws Exception {
        when(geocodingClient.reverse(anyDouble(), anyDouble())).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/reverse").param("latitude", "-48.8767").param("longitude", "-123.3933"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.found").value(false))
                .andExpect(jsonPath("$.location").value(nullValue()))
                .andExpect(jsonPath("$.message").value("No address found"));
    }

    @Test
    @DisplayName("Reference: invalid coordinates are 400 and the client is not called")
    void invalidCoordinates() throws Exception {
        mockMvc.perform(get("/api/reverse").param("latitude", "91").param("longitude", "44.5"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Latitude must be between -90 and 90"));
        mockMvc.perform(get("/api/reverse").param("latitude", "40.1").param("longitude", "-181"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Longitude must be between -180 and 180"));
        mockMvc.perform(get("/api/reverse").param("latitude", "abc").param("longitude", "44.5"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Parameter 'latitude' must be a number"));
        mockMvc.perform(get("/api/reverse").param("latitude", "40.1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Parameter 'longitude' is required"));

        verifyNoInteractions(geocodingClient);
    }

    @Test
    @DisplayName("Reference: provider timeout is 504")
    void providerTimeout() throws Exception {
        when(geocodingClient.search(anyString(), anyInt()))
                .thenThrow(new ProviderTimeoutException("Geoapify address search timed out", null));

        mockMvc.perform(get("/api/search").param("text", "Yerevan"))
                .andExpect(status().isGatewayTimeout())
                .andExpect(jsonPath("$.title").value("Address service is too slow"));
    }

    @Test
    @DisplayName("Reference: other provider failure is 502 with a safe message only")
    void providerFailure() throws Exception {
        when(geocodingClient.reverse(anyDouble(), anyDouble()))
                .thenThrow(new ProviderException("Geoapify reverse geocoding failed",
                        new RuntimeException("GET https://api.geoapify.com/...?apiKey=test-backend-key")));

        mockMvc.perform(get("/api/reverse").param("latitude", "40.18").param("longitude", "44.51"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.title").value("Address service has a problem"))
                .andExpect(content().string(allOf(
                        not(containsString("test-backend-key")),
                        not(containsString("apiKey")))));
    }

    @Test
    @DisplayName("Reference: unfinished integration is 501 \"Integration not implemented yet\"")
    void notImplemented() throws Exception {
        when(geocodingClient.search(anyString(), anyInt()))
                .thenThrow(new TaskNotImplementedException(1, "address search"));
        when(geocodingClient.reverse(anyDouble(), anyDouble()))
                .thenThrow(new TaskNotImplementedException(4, "reverse geocoding"));

        mockMvc.perform(get("/api/search").param("text", "Yerevan"))
                .andExpect(status().isNotImplemented())
                .andExpect(jsonPath("$.title").value("Integration not implemented yet"))
                .andExpect(jsonPath("$.todo").value(1));
        mockMvc.perform(get("/api/reverse").param("latitude", "40.18").param("longitude", "44.51"))
                .andExpect(status().isNotImplemented())
                .andExpect(jsonPath("$.title").value("Integration not implemented yet"))
                .andExpect(jsonPath("$.todo").value(4));
    }
}
