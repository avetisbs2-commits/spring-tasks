package com.example.mapbuddy.web;

import com.example.mapbuddy.config.MapProperties;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * The only HTML page: GET / -> templates/index.html.
 *
 * The page gets only browser settings: the tile key, style, and start position.
 * The backend Geoapify key is NOT in the model and never reaches the browser.
 *
 * PROVIDED CODE - students do not need to change it.
 */
@Controller
public class MapPageController {

    private final MapProperties map;

    public MapPageController(MapProperties map) {
        this.map = map;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("tilesConfigured", map.hasTileApiKey());
        model.addAttribute("tileApiKey", map.hasTileApiKey() ? map.tileApiKey() : "");
        model.addAttribute("tileStyle", map.tileStyle());
        model.addAttribute("startLatitude", map.startLatitude());
        model.addAttribute("startLongitude", map.startLongitude());
        model.addAttribute("startZoom", map.startZoom());
        return "index";
    }
}
