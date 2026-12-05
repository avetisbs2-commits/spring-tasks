package com.example.weatherbuddy.support;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Base class for tests that start the whole application.
 * Both Open-Meteo URLs point to one shared FakeOpenMeteoServer,
 * so every test class reuses the same Spring context.
 *
 * Read timeout in tests: 500 ms (see src/test/resources/application.properties).
 *
 * PROVIDED TEST CODE - students do not need to change it.
 */
@SpringBootTest
@AutoConfigureMockMvc
public abstract class FakeProviderTest {

    protected static final FakeOpenMeteoServer provider = new FakeOpenMeteoServer();

    @DynamicPropertySource
    static void openMeteoUrls(DynamicPropertyRegistry registry) {
        registry.add("weather-buddy.open-meteo.geocoding-base-url", provider::baseUrl);
        registry.add("weather-buddy.open-meteo.weather-base-url", provider::baseUrl);
    }

    @Autowired
    protected MockMvc mockMvc;

    @BeforeEach
    void resetProvider() {
        provider.reset();
    }
}
