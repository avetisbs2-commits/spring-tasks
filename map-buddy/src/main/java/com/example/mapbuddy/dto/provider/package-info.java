/**
 * TODO 2: Provider-response DTOs. Put YOUR Geoapify DTOs in this package.
 *
 * This package is empty on purpose. Read the JSON that Geoapify really sends
 * (try the requests yourself, see TODO.md), then write small Java records
 * with only the fields you need.
 *
 * Tips:
 *  - Jackson maps JSON field names to record components. Use @JsonProperty when
 *    a JSON name is not a good Java name.
 *  - Add @JsonIgnoreProperties(ignoreUnknown = true): Geoapify sends many fields you do not need.
 *  - A missing JSON field becomes null (use Double / String, not double, when a field can be missing).
 *  - The answer format depends on your request. GeoJSON and plain JSON have different shapes,
 *    and GeoJSON stores a point as [longitude, latitude].
 *
 * These DTOs stay inside the integration. Controllers and services use
 * com.example.mapbuddy.dto.Location only.
 */
package com.example.mapbuddy.dto.provider;
