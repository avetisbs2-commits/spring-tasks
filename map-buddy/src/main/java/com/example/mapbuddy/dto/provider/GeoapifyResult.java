package com.example.mapbuddy.dto.provider;

public record GeoapifyResult(
        String formatted,
        Double lat,
        Double lon,
        String city,
        String country
) {}
