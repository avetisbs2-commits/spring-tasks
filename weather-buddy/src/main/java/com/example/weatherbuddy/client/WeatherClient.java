package com.example.weatherbuddy.client;

import com.example.weatherbuddy.config.HttpClientConfig;
import com.example.weatherbuddy.dto.provider.ForecastResponse;
import com.example.weatherbuddy.exception.TaskNotImplementedException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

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
        // TODO 1: Weather client.
        // Send GET {weather-base-url}/v1/forecast with these query parameters:
        //     latitude          = latitude
        //     longitude         = longitude
        //     current           = CURRENT_FIELDS
        //     timezone          = auto        (local time of the place)
        //     temperature_unit  = celsius
        //     wind_speed_unit   = kmh
        //     precipitation_unit = mm
        // Read the JSON body into ForecastResponse.class and return it.
        // Like GeocodingClient: catch RestClientException and
        //     throw errorTranslator.translate("weather", exception);
        // Use GeocodingClient.search(...) as your example.
        throw new TaskNotImplementedException(1, "weather client");
    }
}
