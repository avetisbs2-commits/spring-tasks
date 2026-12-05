package com.example.mapbuddy.config;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Browser map settings (prefix "map-buddy.map").
 *
 *   tile-api-key   - BROWSER key for map tiles, from GEOAPIFY_TILE_API_KEY.
 *                    This key IS sent to the browser, because the browser loads the tiles.
 *                    Use a separate key and restrict it in the Geoapify dashboard
 *                    (allowed HTTP referrers / origins, for example http://localhost:8088).
 *                    Empty -> the page shows a setup message instead of tiles.
 *   tile-style     - Geoapify map style, for example osm-bright
 *   start-*        - where the map starts (Yerevan)
 *
 * PROVIDED CODE - students do not need to change it.
 */
@Validated
@ConfigurationProperties(prefix = "map-buddy.map")
public record MapProperties(
        String tileApiKey,
        @NotBlank String tileStyle,
        @DecimalMin("-90") @DecimalMax("90") double startLatitude,
        @DecimalMin("-180") @DecimalMax("180") double startLongitude,
        @Min(1) @Max(20) int startZoom) {

    public boolean hasTileApiKey() {
        return tileApiKey != null && !tileApiKey.isBlank();
    }
}
