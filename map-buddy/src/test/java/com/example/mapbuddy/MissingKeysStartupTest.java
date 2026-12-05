package com.example.mapbuddy;

import com.example.mapbuddy.config.GeoapifyProperties;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * REFERENCE TESTS - green from the start.
 * Without any keys the application still starts, and the page explains the setup.
 */
@SpringBootTest(properties = {
        "map-buddy.geoapify.api-key=",
        "map-buddy.map.tile-api-key="
})
@AutoConfigureMockMvc
class MissingKeysStartupTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    GeoapifyProperties geoapifyProperties;

    @Test
    @DisplayName("Reference: the app starts without keys")
    void startsWithoutKeys() {
        assertThat(geoapifyProperties.hasApiKey()).isFalse();
    }

    @Test
    @DisplayName("Reference: without a tile key the page shows a setup message and loads no tiles")
    void setupMessageWithoutTileKey() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(allOf(
                        containsString("Map tiles are not configured"),
                        containsString("GEOAPIFY_TILE_API_KEY"),
                        containsString("data-tiles-configured=\"false\""),
                        not(containsString("test-tile-key")),
                        not(containsString("test-backend-key")))));
    }

    @Test
    @DisplayName("Reference: toString() of the settings hides the backend key")
    void propertiesHideKey() {
        GeoapifyProperties withKey = new GeoapifyProperties("https://api.geoapify.com", "secret-123",
                java.time.Duration.ofSeconds(1), java.time.Duration.ofSeconds(1));
        assertThat(withKey.toString()).doesNotContain("secret-123").contains("***");
    }
}
