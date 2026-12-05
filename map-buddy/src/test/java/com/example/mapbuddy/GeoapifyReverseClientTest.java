package com.example.mapbuddy;

import com.example.mapbuddy.client.GeocodingClient;
import com.example.mapbuddy.dto.Location;
import com.example.mapbuddy.support.FakeGeoapifyServer;
import com.example.mapbuddy.support.FakeGeoapifyServer.RecordedRequest;
import com.example.mapbuddy.support.FakeGeoapifyTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

/**
 * STUDENT TASK - TODO 4, 5. Red until reverse geocoding is written.
 */
class GeoapifyReverseClientTest extends FakeGeoapifyTest {

    private static final String REVERSE_PATH = "/v1/geocode/reverse";

    @Autowired
    GeocodingClient geocodingClient;

    @Test
    @DisplayName("TODO 4: reverse lookup calls the documented endpoint with lat, lon, language, and API key")
    void sendsReverseRequest() {
        provider.respondWithFixture(REVERSE_PATH, "reverse-abovyan");

        geocodingClient.reverse(40.1811, 44.5136);

        RecordedRequest request = provider.onlyRequest();
        assertThat(request.path()).isEqualTo(REVERSE_PATH);
        assertThat(request.query())
                .as("lat must be the latitude and lon the longitude - check the order")
                .containsEntry("lat", "40.1811")
                .containsEntry("lon", "44.5136");
        assertThat(request.query())
                .containsEntry("lang", "en")
                .containsEntry("limit", "1")
                .containsEntry("apiKey", FakeGeoapifyServer.API_KEY);
    }

    @Test
    @DisplayName("TODO 5: reverse JSON is mapped to Location with the right coordinate order")
    void mapsReverseResult() {
        provider.respondWithFixture(REVERSE_PATH, "reverse-abovyan");

        Optional<Location> result = geocodingClient.reverse(40.1811, 44.5136);

        assertThat(result).isPresent();
        Location location = result.get();
        assertThat(location.address()).isEqualTo("Abovyan Street 1, Yerevan 0001, Armenia");
        assertThat(location.city()).isEqualTo("Yerevan");
        assertThat(location.country()).isEqualTo("Armenia");
        assertThat(location.latitude()).as("latitude").isCloseTo(40.18112, within(0.00001));
        assertThat(location.longitude()).as("longitude").isCloseTo(44.51359, within(0.00001));
    }

    @Test
    @DisplayName("TODO 5: no address at the point -> Optional.empty()")
    void noAddress() {
        provider.respondWithFixture(REVERSE_PATH, "reverse-empty");

        assertThat(geocodingClient.reverse(-48.8767, -123.3933)).isEmpty();
    }
}
