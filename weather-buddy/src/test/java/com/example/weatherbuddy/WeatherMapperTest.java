package com.example.weatherbuddy;

import com.example.weatherbuddy.dto.CurrentWeather;
import com.example.weatherbuddy.dto.provider.ForecastResponse;
import com.example.weatherbuddy.exception.ProviderDataException;
import com.example.weatherbuddy.service.WeatherMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static com.example.weatherbuddy.support.FakeOpenMeteoServer.fixture;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** STUDENT TASK - TODO 2. Red until WeatherMapper.toCurrentWeather(...) is written. */
class WeatherMapperTest {

    private final ObjectMapper json = new ObjectMapper();
    private final WeatherMapper mapper = new WeatherMapper();

    private ForecastResponse read(String name) throws Exception {
        return json.readValue(fixture(name), ForecastResponse.class);
    }

    @Test
    @DisplayName("TODO 2: provider response is mapped with units and a timestamp with offset")
    void mapsValuesUnitsAndTime() throws Exception {
        CurrentWeather weather = mapper.toCurrentWeather(read("forecast-yerevan.json"));

        assertThat(weather.latitude()).isEqualTo(40.17843);
        assertThat(weather.longitude()).isEqualTo(44.466248);
        assertThat(weather.observedAt())
                .isEqualTo(OffsetDateTime.of(2026, 12, 5, 12, 15, 0, 0, ZoneOffset.ofHours(4)));
        assertThat(weather.timezone()).isEqualTo("Asia/Yerevan");
        assertThat(weather.timezoneAbbreviation()).isEqualTo("GMT+4");
        assertThat(weather.temperature()).isEqualTo(3.8);
        assertThat(weather.temperatureUnit()).isEqualTo("°C");
        assertThat(weather.precipitation()).isEqualTo(0.4);
        assertThat(weather.precipitationUnit()).isEqualTo("mm");
        assertThat(weather.windSpeed()).isEqualTo(12.6);
        assertThat(weather.windSpeedUnit()).isEqualTo("km/h");
        assertThat(weather.weatherCode()).isEqualTo(61);
    }

    @Test
    @DisplayName("TODO 2: missing \"current\" block is a ProviderDataException")
    void missingCurrentBlock() throws Exception {
        ForecastResponse response = read("forecast-missing-current.json");

        assertThatThrownBy(() -> mapper.toCurrentWeather(response))
                .isInstanceOf(ProviderDataException.class);
    }

    @Test
    @DisplayName("TODO 2: missing temperature is a ProviderDataException, not 0 °C")
    void missingTemperature() throws Exception {
        ForecastResponse response = read("forecast-missing-temperature.json");

        assertThatThrownBy(() -> mapper.toCurrentWeather(response))
                .isInstanceOf(ProviderDataException.class);
    }
}
