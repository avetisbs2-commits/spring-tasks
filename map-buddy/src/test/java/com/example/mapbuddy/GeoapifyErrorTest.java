package com.example.mapbuddy;

import com.example.mapbuddy.client.GeoapifyGeocodingClient;
import com.example.mapbuddy.client.GeocodingClient;
import com.example.mapbuddy.config.GeoapifyProperties;
import com.example.mapbuddy.exception.ProviderException;
import com.example.mapbuddy.exception.ProviderTimeoutException;
import com.example.mapbuddy.support.FakeGeoapifyServer;
import com.example.mapbuddy.support.FakeGeoapifyTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

/**
 * STUDENT TASK - TODO 6 (and TODO 1 / 4 for the calls). Red until errors are translated.
 * Provider failures must become ProviderException; timeouts ProviderTimeoutException.
 * Messages must never contain the API key or the provider's raw error body.
 */
class GeoapifyErrorTest extends FakeGeoapifyTest {

    private static final String SEARCH_PATH = "/v1/geocode/search";
    private static final String REVERSE_PATH = "/v1/geocode/reverse";

    @Autowired
    GeocodingClient geocodingClient;

    @Autowired
    GeoapifyProperties properties;

    @Test
    @DisplayName("TODO 6: wrong API key (401) -> ProviderException with a safe message")
    void unauthorized() {
        provider.respond(SEARCH_PATH, 401, FakeGeoapifyServer.fixture("error-401.json"));

        ProviderException error = catchThrowableOfType(ProviderException.class,
                () -> geocodingClient.search("Yerevan", 5));

        assertThat(error).isNotNull().isNotInstanceOf(ProviderTimeoutException.class);
        assertSafeMessage(error);
    }

    @Test
    @DisplayName("TODO 6: provider server error (500) -> ProviderException with a safe message")
    void serverError() {
        provider.respond(REVERSE_PATH, 500, FakeGeoapifyServer.fixture("error-500.json"));

        ProviderException error = catchThrowableOfType(ProviderException.class,
                () -> geocodingClient.reverse(40.18, 44.51));

        assertThat(error).isNotNull().isNotInstanceOf(ProviderTimeoutException.class);
        assertSafeMessage(error);
    }

    @Test
    @DisplayName("TODO 6: broken JSON -> ProviderException")
    void brokenJson() {
        provider.respond(SEARCH_PATH, 200, FakeGeoapifyServer.fixture("broken.json"));

        assertThatThrownBy(() -> geocodingClient.search("Yerevan", 5))
                .isInstanceOf(ProviderException.class)
                .isNotInstanceOf(ProviderTimeoutException.class);
    }

    @Test
    @DisplayName("TODO 6: slow search answer -> ProviderTimeoutException")
    void searchTimeout() {
        provider.respondSlowly(SEARCH_PATH, "search-republic-square", Duration.ofMillis(1500));

        ProviderTimeoutException error = catchThrowableOfType(ProviderTimeoutException.class,
                () -> geocodingClient.search("Yerevan", 5));

        assertThat(error).isNotNull();
        assertSafeMessage(error);
    }

    @Test
    @DisplayName("TODO 6: slow reverse answer -> ProviderTimeoutException")
    void reverseTimeout() {
        provider.respondSlowly(REVERSE_PATH, "reverse-abovyan", Duration.ofMillis(1500));

        assertThatThrownBy(() -> geocodingClient.reverse(40.18, 44.51))
                .isInstanceOf(ProviderTimeoutException.class);
    }

    @Test
    @DisplayName("TODO 6: no connection -> ProviderException, not a timeout")
    void connectionRefused() {
        // Port 9 ("discard") has no server on 127.0.0.1, so the connection is refused at once.
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(1));
        requestFactory.setReadTimeout(Duration.ofSeconds(1));
        RestClient unreachable = RestClient.builder()
                .baseUrl("http://127.0.0.1:9")
                .requestFactory(requestFactory)
                .build();
        GeocodingClient client = new GeoapifyGeocodingClient(unreachable, properties);

        assertThatThrownBy(() -> client.search("Yerevan", 5))
                .isInstanceOf(ProviderException.class)
                .isNotInstanceOf(ProviderTimeoutException.class);
    }

    private static void assertSafeMessage(Throwable error) {
        assertThat(error.getMessage())
                .as("exception message must be safe")
                .isNotBlank()
                .doesNotContain(FakeGeoapifyServer.API_KEY)
                .doesNotContain("apiKey")
                .doesNotContain("SECRET-PROVIDER-DETAIL");
    }
}
