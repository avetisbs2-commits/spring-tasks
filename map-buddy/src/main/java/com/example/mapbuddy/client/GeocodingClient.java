package com.example.mapbuddy.client;

import com.example.mapbuddy.dto.Location;

import java.util.List;
import java.util.Optional;

/**
 * What our application needs from a geocoding provider.
 * The services, controllers, and the page only know this interface.
 * Your class GeoapifyGeocodingClient implements it.
 *
 * Rules for every implementation:
 *  - Addresses are in English.
 *  - Coordinates in Location are always latitude first, then longitude.
 *  - Never return an invented address. A failure is an exception, not an empty result.
 *  - Provider timeout (connect or read)  -> throw ProviderTimeoutException
 *  - Any other provider failure          -> throw ProviderException
 *    (error status, wrong key, broken JSON, a result without coordinates, no connection)
 *  - Exception messages never contain the API key or the provider's raw error body.
 *
 * PROVIDED CODE - students do not need to change it.
 */
public interface GeocodingClient {

    /**
     * Forward geocoding: free text -> matching addresses.
     *
     * @param text  address text typed by the user, already trimmed, for example "Republic Square, Yerevan"
     * @param limit the maximum number of results the provider should return
     * @return matches in the provider's order; an empty list (never null) when nothing matches
     */
    List<Location> search(String text, int limit);

    /**
     * Reverse geocoding: a point -> the nearest address.
     *
     * @param latitude  -90 .. 90
     * @param longitude -180 .. 180
     * @return the address, or Optional.empty() when the provider knows no address there
     */
    Optional<Location> reverse(double latitude, double longitude);
}
