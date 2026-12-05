package com.example.mapbuddy.client;

import com.example.mapbuddy.config.GeoapifyProperties;
import com.example.mapbuddy.config.HttpClientConfig;
import com.example.mapbuddy.dto.Location;
import com.example.mapbuddy.exception.ProviderException;
import com.example.mapbuddy.exception.ProviderTimeoutException;
import com.example.mapbuddy.exception.TaskNotImplementedException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Optional;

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
        throw new TaskNotImplementedException(1, "address search");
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
        throw new TaskNotImplementedException(4, "reverse geocoding");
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
        return new TaskNotImplementedException(6, "error translation for " + operation);
    }
}
