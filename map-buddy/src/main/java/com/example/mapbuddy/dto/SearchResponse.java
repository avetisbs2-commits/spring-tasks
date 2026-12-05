package com.example.mapbuddy.dto;

import java.util.List;

/**
 * Answer of GET /api/search.
 * results is never null. When it is empty, message has a friendly text.
 *
 * PROVIDED CODE - students do not need to change it.
 */
public record SearchResponse(
        String query,
        List<Location> results,
        String message) {
}
