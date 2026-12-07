package com.example.mapbuddy.client;

import com.example.mapbuddy.config.GeoapifyProperties;
import com.example.mapbuddy.config.HttpClientConfig;
import com.example.mapbuddy.dto.Location;
import com.example.mapbuddy.dto.provider.GeoapifySearchResponse;
import com.example.mapbuddy.exception.ProviderException;
import com.example.mapbuddy.exception.ProviderTimeoutException;
import com.example.mapbuddy.exception.TaskNotImplementedException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeoutException;

/**
 * STUDENT TASK - the Geoapify integration (TODO 1 - 6).
 *
 * Docs: https://apidocs.geoapify.com/  (Geocoding API: forward and reverse geocoding)
 *
 * Provided for you:
 *  - restClient: base URL, Accept: application/json, and finite timeouts are already set
 *    (see HttpClientConfig). Use relative paths, for example .uri(uriBuilder -> uriBuilder.path(...)...).
 *  - properties.apiKey(): the backend API key (may be empty on a computer without a key).
 *  - Location, ProviderException, ProviderTimeoutException.
 *
 * Your job: find the endpoints and parameters in the documentation, send the requests,
 * read the JSON into your own DTOs (package dto.provider), and map them to Location.
 * Do not change the method signatures: the rest of the application uses them.
 *
 * COORDINATE ORDER - check it every time:
 *  - our Location:        latitude, longitude
 *  - Leaflet (browser):   [latitude, longitude]
 *  - GeoJSON:             [longitude, latitude]
 *  - Geoapify parameters and fields: read the docs.
 * Yerevan is about latitude 40.18, longitude 44.51. If you see 44.51 as latitude, you swapped them.
 */
@Component
public class GeoapifyGeocodingClient implements GeocodingClient {

    private final RestClient restClient;
    private final GeoapifyProperties properties;

    public GeoapifyGeocodingClient(@Qualifier(HttpClientConfig.GEOAPIFY) RestClient restClient,
                                   GeoapifyProperties properties) {
        this.restClient = restClient;
        this.properties = properties;
    }

    @Override
    public List<Location> search(String text, int limit) {
        // TODO 1: Find and call the address-search endpoint (forward geocoding).
        //   - Find the endpoint path and its parameters in the Geoapify documentation.
        //   - Send: the text, the limit, English as the language, and the API key
        //     (properties.apiKey()). Let uriBuilder encode the values; never build the URL by hand.
        //   - Choose the response format you want and read the body into your DTO from TODO 2.
        //   - Wrap the call in try/catch(RestClientException) and
        //     throw translateError("address search", exception)   (TODO 6).
        //
        // TODO 3: Map the search results to List<Location>.
        //   - address = the provider's full formatted address
        //   - latitude / longitude = the point of the result. Check the coordinate order!
        //   - city and country are optional: keep null when they are missing.
        //   - No results (empty list, or the list is missing) -> return List.of().
        //   - A result without coordinates is unusable data -> throw a ProviderException.
        //   Write the mapping as a small private method, for example toLocation(YourResultDto).
        GeoapifySearchResponse response;

        try {
            response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/v1/geocode/search")
                            .queryParam("text", text)
                            .queryParam("limit", limit)
                            .queryParam("lang", "en")
                            .queryParam("format", "json")
                            .queryParam("apiKey", properties.apiKey())
                            .build())
                    .retrieve()
                    .body(GeoapifySearchResponse.class);

        } catch (RestClientException exception) {
            throw translateError("address search", exception);
        }

        return toLocation(response);
    }


private List<Location> toLocation(GeoapifySearchResponse response) {

    if (response == null ||
            response.results() == null ||
            response.results().isEmpty()) {
        return List.of();
    }

    return response.results().stream()
            .map(result -> {
                if (result == null ||
                        result.lat() == null ||
                        result.lon() == null ||
                        !Double.isFinite(result.lat()) ||
                        !Double.isFinite(result.lon()) ||
                        result.lat() < -90 || result.lat() > 90 ||
                        result.lon() < -180 || result.lon() > 180 ||
                        result.formatted() == null ||
                        result.formatted().isBlank()) {
                    throw new ProviderException(
                            "Geoapify returned invalid location data"
                    );
                }

                return new Location(
                        result.formatted(),
                        result.lat(),
                        result.lon(),
                        result.city(),
                        result.country()
                );
            })
            .toList();
}


    @Override
    public Optional<Location> reverse(double latitude, double longitude) {
        // TODO 4: Find and call the reverse-geocoding endpoint.
        //   - Find the endpoint path and the names of the coordinate parameters in the docs.
        //     Which one is latitude? Which one is longitude?
        //   - Send the coordinates, English as the language, and the API key.
        //   - Ask for one result only.
        //   - Same error handling as TODO 1: translateError("reverse geocoding", exception).
        //
        // TODO 5: Map the reverse-geocoding response.
        //   - First result -> Optional.of(location), the same mapping as TODO 3.
        //   - No result -> Optional.empty(). The page then shows "No address found".
        //   - Do not invent an address and do not return the clicked point as an address.
        GeoapifySearchResponse response;

        try {
            response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/v1/geocode/reverse")
                            .queryParam("lat", latitude)
                            .queryParam("lon", longitude)
                            .queryParam("limit", 1)
                            .queryParam("lang", "en")
                            .queryParam("format", "json")
                            .queryParam("apiKey", properties.apiKey())
                            .build())
                    .retrieve()
                    .body(GeoapifySearchResponse.class);

        } catch (RestClientException exception) {
            throw translateError("reverse geocoding", exception);
        }

        return toLocation(response)
                .stream()
                .findFirst();
    }

    /**
     * Turns a RestClient error into our application exception. The caller throws the result.
     *
     * @param operation short text for the message, for example "address search"
     * @param exception the error from RestClient
     */
    RuntimeException translateError(String operation, RestClientException exception) {
        // TODO 6: Translate provider errors and timeouts.
        // Return (do not throw) one of the exceptions below and keep the original as the cause:
        //   - the request timed out (look at the cause of the RestClientException)
        //         -> new ProviderTimeoutException(...)
        //   - anything else: 4xx/5xx status (for example a wrong API key), broken JSON,
        //     connection refused ...
        //         -> new ProviderException(...)
        // Use a short, safe message such as "Geoapify " + operation + " failed".
        // NEVER put exception.getMessage() in your message: it can contain the request URL
        // with the API key. Never copy the provider's error body either.
        // Do not return an empty result here: a failure must stay a failure.
        for (Throwable cause = exception;
             cause != null;
             cause = cause.getCause()) {

            if (cause instanceof SocketTimeoutException ||
                    cause instanceof HttpTimeoutException ||
                    cause instanceof TimeoutException) {

                return new ProviderTimeoutException(
                        "Geoapify " + operation + " timed out",
                        exception
                );
            }
        }

        return new ProviderException(
                "Geoapify " + operation + " failed",
                exception
        );
    }
}
