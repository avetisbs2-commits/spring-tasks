package com.example.weatherbuddy.client;

import com.example.weatherbuddy.config.HttpClientConfig;
import com.example.weatherbuddy.dto.provider.GeocodingResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * REFERENCE INTEGRATION - complete. Read it before you write WeatherClient (TODO 1).
 *
 * Calls:  GET {geocoding-base-url}/v1/search?name=Yerevan&count=10&language=en&format=json
 * Docs:   https://open-meteo.com/en/docs/geocoding-api
 *
 * 1. uriBuilder adds the query parameters and encodes them (spaces, Unicode ...).
 * 2. retrieve() sends the request. A 4xx or 5xx status becomes an exception.
 * 3. body(...) reads the JSON into our provider DTO.
 * 4. Any RestClientException goes to ProviderErrorTranslator (TODO 5).
 *
 * PROVIDED CODE - students do not need to change it.
 */
@Component
public class GeocodingClient {

    static final int MAX_RESULTS = 10;

    private final RestClient restClient;
    private final ProviderErrorTranslator errorTranslator;

    public GeocodingClient(@Qualifier(HttpClientConfig.GEOCODING) RestClient restClient,
                           ProviderErrorTranslator errorTranslator) {
        this.restClient = restClient;
        this.errorTranslator = errorTranslator;
    }

    public GeocodingResponse search(String name) {
        try {
            return restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/v1/search")
                            .queryParam("name", name)
                            .queryParam("count", MAX_RESULTS)
                            .queryParam("language", "en")
                            .queryParam("format", "json")
                            .build())
                    .retrieve()
                    .body(GeocodingResponse.class);
        } catch (RestClientException exception) {
            throw errorTranslator.translate("city search", exception);
        }
    }
}
