package com.example.mapbuddy.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Tells you at startup which keys are missing. It never logs the keys themselves.
 * Missing keys do not stop the application.
 *
 * PROVIDED CODE - students do not need to change it.
 */
@Component
public class StartupCheck {

    private static final Logger log = LoggerFactory.getLogger(StartupCheck.class);

    private final GeoapifyProperties geoapify;
    private final MapProperties map;

    public StartupCheck(GeoapifyProperties geoapify, MapProperties map) {
        this.geoapify = geoapify;
        this.map = map;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void checkKeys() {
        if (!geoapify.hasApiKey()) {
            log.warn("GEOAPIFY_API_KEY is not set. Address search and reverse lookup will fail at Geoapify.");
        }
        if (!map.hasTileApiKey()) {
            log.warn("GEOAPIFY_TILE_API_KEY is not set. The page shows a setup message instead of map tiles.");
        }
    }
}
