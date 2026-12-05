package com.example.mapbuddy.support;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Base class for tests that start the whole application with the REAL GeocodingClient
 * (your GeoapifyGeocodingClient) against one shared FakeGeoapifyServer.
 *
 * Backend key in tests: "test-backend-key". Read timeout in tests: 500 ms
 * (see src/test/resources/application.properties).
 *
 * PROVIDED TEST CODE - students do not need to change it.
 */
@SpringBootTest
@AutoConfigureMockMvc
public abstract class FakeGeoapifyTest {

    protected static final FakeGeoapifyServer provider = new FakeGeoapifyServer();

    @DynamicPropertySource
    static void geoapifyUrl(DynamicPropertyRegistry registry) {
        registry.add("map-buddy.geoapify.base-url", provider::baseUrl);
    }

    @Autowired
    protected MockMvc mockMvc;

    @BeforeEach
    void resetProvider() {
        provider.reset();
    }
}
