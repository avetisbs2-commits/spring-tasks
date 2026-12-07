package com.example.weatherbuddy.client;

import com.example.weatherbuddy.config.HttpClientConfig;
import com.example.weatherbuddy.dto.provider.ForecastResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Calls the Open-Meteo forecast API for the current weather.
 * Docs: https://open-meteo.com/en/docs
 *
 * The constructor and the field list are provided. The method body is a student task.
 */
@Component
public class WeatherClient {

    /** The current-weather variables we need. They match ForecastResponse.Current. */
    public static final String CURRENT_FIELDS = "temperature_2m,precipitation,weather_code,wind_speed_10m";

    private final RestClient restClient;
    private final ProviderErrorTranslator errorTranslator;

    public WeatherClient(@Qualifier(HttpClientConfig.WEATHER) RestClient restClient,
                         ProviderErrorTranslator errorTranslator) {
        this.restClient = restClient;
        this.errorTranslator = errorTranslator;
    }

    public ForecastResponse currentWeather(double latitude, double longitude) {
        try {
            return restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/v1/forecast")
                            .queryParam("latitude", latitude)
                            .queryParam("longitude", longitude)
                            .queryParam("current", CURRENT_FIELDS)
                            .queryParam("timezone", "auto")
                            .queryParam("temperature_unit", "celsius")
                            .queryParam("wind_speed_unit", "kmh")
                            .queryParam("precipitation_unit", "mm")
                            .build())
                    .retrieve()
                    .body(ForecastResponse.class);
        } catch (RestClientException exception) {
            throw errorTranslator.translate("weather", exception);
        }
    }
}
