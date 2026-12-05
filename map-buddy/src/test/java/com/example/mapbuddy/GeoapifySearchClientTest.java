package com.example.mapbuddy;

import com.example.mapbuddy.client.GeocodingClient;
import com.example.mapbuddy.dto.Location;
import com.example.mapbuddy.exception.ProviderException;
import com.example.mapbuddy.exception.ProviderTimeoutException;
import com.example.mapbuddy.support.FakeGeoapifyServer;
import com.example.mapbuddy.support.FakeGeoapifyServer.RecordedRequest;
import com.example.mapbuddy.support.FakeGeoapifyTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

/**
 * STUDENT TASK - TODO 1, 2, 3. Red until address search is written.
 * The real GeoapifyGeocodingClient talks to FakeGeoapifyServer over HTTP.
 * The fake server answers in GeoJSON or plain JSON, depending on the "format" you send.
 */
class GeoapifySearchClientTest extends FakeGeoapifyTest {

    private static final String SEARCH_PATH = "/v1/geocode/search";

    @Autowired
    GeocodingClient geocodingClient;

    @Test
    @DisplayName("TODO 1: search calls the documented endpoint with text, limit, language, and API key")
    void sendsSearchRequest() {
        provider.respondWithFixture(SEARCH_PATH, "search-republic-square");

        geocodingClient.search("Republic Square, Yerevan", 5);

        RecordedRequest request = provider.onlyRequest();
        assertThat(request.path()).isEqualTo(SEARCH_PATH);
        assertThat(request.query())
                .containsEntry("text", "Republic Square, Yerevan")
                .containsEntry("limit", "5")
                .containsEntry("lang", "en")
                .containsEntry("apiKey", FakeGeoapifyServer.API_KEY);
    }

    @Test
    @DisplayName("TODO 1: search text with spaces, commas, and Armenian letters is encoded correctly")
    void encodesText() {
        provider.respondWithFixture(SEARCH_PATH, "search-republic-square");

        geocodingClient.search("Հանրապետության հրապարակ & 1", 3);

        assertThat(provider.onlyRequest().query())
                .containsEntry("text", "Հանրապետության հրապարակ & 1")
                .containsEntry("limit", "3");
    }

    @Test
    @DisplayName("TODO 2 + 3: search JSON is mapped to Location (address, city, country)")
    void mapsSearchResults() {
        provider.respondWithFixture(SEARCH_PATH, "search-republic-square");

        List<Location> locations = geocodingClient.search("Republic Square, Yerevan", 5);

        assertThat(locations).hasSize(2);
        Location first = locations.get(0);
        assertThat(first.address()).isEqualTo("Republic Square, Yerevan 0010, Armenia");
        assertThat(first.city()).isEqualTo("Yerevan");
        assertThat(first.country()).isEqualTo("Armenia");
        assertThat(locations.get(1).address()).isEqualTo("Republic Square Metro Station, Yerevan 0010, Armenia");
    }

    @Test
    @DisplayName("TODO 3: coordinate order - Yerevan is latitude 40.18, longitude 44.51")
    void keepsCoordinateOrder() {
        provider.respondWithFixture(SEARCH_PATH, "search-republic-square");

        Location first = geocodingClient.search("Republic Square, Yerevan", 5).get(0);

        assertThat(first.latitude())
                .as("latitude (if you see 44.51 here, you swapped latitude and longitude)")
                .isCloseTo(40.1777, within(0.0001));
        assertThat(first.longitude())
                .as("longitude")
                .isCloseTo(44.5126, within(0.0001));
    }

    @Test
    @DisplayName("TODO 3: missing city or country stays null, nothing is invented")
    void optionalFields() {
        provider.respondWithFixture(SEARCH_PATH, "search-optional-fields");

        List<Location> locations = geocodingClient.search("Sevan", 5);

        assertThat(locations).hasSize(2);
        Location lake = locations.get(0);
        assertThat(lake.address()).isEqualTo("Lake Sevan, Gegharkunik Province, Armenia");
        assertThat(lake.city()).isNull();
        assertThat(lake.country()).isEqualTo("Armenia");
        assertThat(lake.latitude()).isCloseTo(40.3833, within(0.0001));
        assertThat(lake.longitude()).isCloseTo(45.2897, within(0.0001));

        Location ocean = locations.get(1);
        assertThat(ocean.address()).isEqualTo("North Atlantic Ocean");
        assertThat(ocean.city()).isNull();
        assertThat(ocean.country()).isNull();
        assertThat(ocean.latitude()).isCloseTo(30.25, within(0.0001));
        assertThat(ocean.longitude()).isCloseTo(-40.5, within(0.0001));
    }

    @Test
    @DisplayName("TODO 3: no matches -> empty list")
    void emptyResults() {
        provider.respondWithFixture(SEARCH_PATH, "search-empty");

        assertThat(geocodingClient.search("Qwxzzzq Street 999", 5)).isEmpty();
    }

    @Test
    @DisplayName("TODO 3: a result without coordinates is a provider failure, not a fake point")
    void missingCoordinates() {
        provider.respondWithFixture(SEARCH_PATH, "search-missing-coordinates");

        assertThatThrownBy(() -> geocodingClient.search("Broken", 5))
                .isInstanceOf(ProviderException.class)
                .isNotInstanceOf(ProviderTimeoutException.class);
    }
}
