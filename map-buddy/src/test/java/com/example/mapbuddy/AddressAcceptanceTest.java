package com.example.mapbuddy;

import com.example.mapbuddy.support.FakeGeoapifyServer;
import com.example.mapbuddy.support.FakeGeoapifyTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * STUDENT TASK - acceptance tests for TODO 1 - 6.
 * The whole application: our API -> AddressService -> your client -> FakeGeoapifyServer.
 * Green when the integration is finished.
 */
class AddressAcceptanceTest extends FakeGeoapifyTest {

    private static final String SEARCH_PATH = "/v1/geocode/search";
    private static final String REVERSE_PATH = "/v1/geocode/reverse";

    @Test
    @DisplayName("TODO 1-3: GET /api/search returns real provider results")
    void search() throws Exception {
        provider.respondWithFixture(SEARCH_PATH, "search-republic-square");

        mockMvc.perform(get("/api/search").param("text", "Republic Square, Yerevan"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.results", hasSize(2)))
                .andExpect(jsonPath("$.results[0].address").value("Republic Square, Yerevan 0010, Armenia"))
                .andExpect(jsonPath("$.results[0].latitude").value(closeTo(40.1777, 0.0001)))
                .andExpect(jsonPath("$.results[0].longitude").value(closeTo(44.5126, 0.0001)))
                .andExpect(content().string(not(containsString(FakeGeoapifyServer.API_KEY))));
    }

    @Test
    @DisplayName("TODO 1-3: no matches -> 200 with [] and a friendly message")
    void searchEmpty() throws Exception {
        provider.respondWithFixture(SEARCH_PATH, "search-empty");

        mockMvc.perform(get("/api/search").param("text", "Qwxzzzq Street 999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.results", hasSize(0)))
                .andExpect(jsonPath("$.message").value(containsString("No addresses found")));
    }

    @Test
    @DisplayName("TODO 4-5: GET /api/reverse returns the address of the point")
    void reverse() throws Exception {
        provider.respondWithFixture(REVERSE_PATH, "reverse-abovyan");

        mockMvc.perform(get("/api/reverse").param("latitude", "40.1811").param("longitude", "44.5136"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.found").value(true))
                .andExpect(jsonPath("$.location.address").value("Abovyan Street 1, Yerevan 0001, Armenia"))
                .andExpect(jsonPath("$.location.latitude").value(closeTo(40.18112, 0.00001)));
    }

    @Test
    @DisplayName("TODO 4-5: no address -> 200 with \"No address found\"")
    void reverseNotFound() throws Exception {
        provider.respondWithFixture(REVERSE_PATH, "reverse-empty");

        mockMvc.perform(get("/api/reverse").param("latitude", "-48.8767").param("longitude", "-123.3933"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.found").value(false))
                .andExpect(jsonPath("$.message").value("No address found"));
    }

    @Test
    @DisplayName("TODO 6: provider failure -> 502 without key or raw provider error")
    void providerFailure() throws Exception {
        provider.respond(SEARCH_PATH, 500, FakeGeoapifyServer.fixture("error-500.json"));

        mockMvc.perform(get("/api/search").param("text", "Yerevan"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.title").value("Address service has a problem"))
                .andExpect(content().string(allOf(
                        not(containsString(FakeGeoapifyServer.API_KEY)),
                        not(containsString("SECRET-PROVIDER-DETAIL")))));
    }

    @Test
    @DisplayName("TODO 6: provider timeout -> 504")
    void providerTimeout() throws Exception {
        provider.respondSlowly(REVERSE_PATH, "reverse-abovyan", Duration.ofMillis(1500));

        mockMvc.perform(get("/api/reverse").param("latitude", "40.18").param("longitude", "44.51"))
                .andExpect(status().isGatewayTimeout())
                .andExpect(jsonPath("$.title").value("Address service is too slow"));
    }
}
