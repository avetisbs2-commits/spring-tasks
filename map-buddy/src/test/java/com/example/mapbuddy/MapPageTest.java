package com.example.mapbuddy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * REFERENCE TESTS - green from the start.
 * The page, the map setup, and key safety, with both test keys set
 * (backend "test-backend-key", browser "test-tile-key").
 */
@SpringBootTest
@AutoConfigureMockMvc
class MapPageTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    @DisplayName("Reference: page has the address form with an explicit Search button and the map")
    void pageHasFormAndMap() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(content().string(allOf(
                        containsString("id=\"search-form\""),
                        containsString("<button id=\"search-button\" type=\"submit\">Search</button>"),
                        containsString("id=\"results\""),
                        containsString("id=\"map\""),
                        containsString("leaflet@1.9.4/dist/leaflet.js"),
                        containsString("/js/app.js"))));
    }

    @Test
    @DisplayName("Reference: map starts in Yerevan and gets the browser tile key")
    void mapStartsInYerevanWithTileKey() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(content().string(allOf(
                        containsString("data-start-lat=\"40.1777\""),
                        containsString("data-start-lon=\"44.5126\""),
                        containsString("data-tiles-configured=\"true\""),
                        containsString("data-tile-key=\"test-tile-key\""),
                        containsString("data-tile-style=\"osm-bright\""),
                        not(containsString("Map tiles are not configured")))));
    }

    @Test
    @DisplayName("Reference: provider attribution is visible on the page")
    void attributionIsVisible() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(content().string(allOf(
                        containsString("Powered by <a href=\"https://www.geoapify.com/\""),
                        containsString("© OpenMapTiles"),
                        containsString("© OpenStreetMap contributors"))));
    }

    @Test
    @DisplayName("Reference: the backend key never reaches HTML or JavaScript")
    void backendKeyIsNotExposed() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(content().string(not(containsString("test-backend-key"))));
        mockMvc.perform(get("/js/app.js"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("test-backend-key"))));
    }

    @Test
    @DisplayName("Reference: JavaScript uses Geoapify tiles, our backend API, and no other tile server")
    void javaScriptUsesGeoapifyTilesAndBackend() throws Exception {
        mockMvc.perform(get("/js/app.js"))
                .andExpect(status().isOk())
                .andExpect(content().string(allOf(
                        containsString("https://maps.geoapify.com/v1/tile/"),
                        containsString("/api/search?text="),
                        containsString("/api/reverse?latitude="),
                        containsString("Integration not implemented yet"),
                        not(containsString("tile.openstreetmap.org")),
                        not(containsString("api.geoapify.com")))));
    }
}
