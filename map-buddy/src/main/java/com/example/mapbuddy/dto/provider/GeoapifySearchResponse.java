package com.example.mapbuddy.dto.provider;

import java.util.List;

public record GeoapifySearchResponse(
        List<GeoapifyResult> results
        ) {}

