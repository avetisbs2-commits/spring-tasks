package com.example.weatherbuddy;

import com.example.weatherbuddy.client.GeocodingClient;
import com.example.weatherbuddy.dto.provider.GeocodingResponse;
import com.example.weatherbuddy.dto.provider.GeocodingResult;
import com.example.weatherbuddy.support.FakeOpenMeteoServer.RecordedRequest;
import com.example.weatherbuddy.support.FakeProviderTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * REFERENCE TESTS - green from the start.
 * The real GeocodingClient sends real HTTP to the fake provider.
 */
class GeocodingClientTest extends FakeProviderTest {

    @Autowired
    GeocodingClient geocodingClient;

    @Test
    @DisplayName("Reference: city search sends the documented query parameters")
    void sendsDocumentedParameters() {
        provider.respondWithFixture("/v1/search", "geocoding-empty.json");

        geocodingClient.search("New York");

        RecordedRequest request = provider.onlyRequest();
        assertThat(request.path()).isEqualTo("/v1/search");
        assertThat(request.query())
                .containsEntry("name", "New York")
                .containsEntry("count", "10")
                .containsEntry("language", "en")
                .containsEntry("format", "json");
    }

    @Test
    @DisplayName("Reference: city search reads the provider JSON into provider DTOs")
    void readsProviderJson() {
        provider.respondWithFixture("/v1/search", "geocoding-yerevan.json");

        GeocodingResponse response = geocodingClient.search("Yerevan");

        assertThat(response.results()).hasSize(3);
        GeocodingResult yerevan = response.results().get(0);
        assertThat(yerevan.name()).isEqualTo("Yerevan");
        assertThat(yerevan.country()).isEqualTo("Armenia");
        assertThat(yerevan.countryCode()).isEqualTo("AM");
        assertThat(yerevan.admin1()).isEqualTo("Yerevan");
        assertThat(yerevan.latitude()).isEqualTo(40.17765);
        assertThat(yerevan.longitude()).isEqualTo(44.5126);
        assertThat(yerevan.timezone()).isEqualTo("Asia/Yerevan");
    }

    @Test
    @DisplayName("Reference: no matching city means no results field")
    void emptyAnswerHasNoResults() {
        provider.respondWithFixture("/v1/search", "geocoding-empty.json");

        assertThat(geocodingClient.search("Qwxzzzq").results()).isNull();
    }
}
