package com.example.weatherbuddy;

import com.example.weatherbuddy.service.WeatherCodeDescriber;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

/** STUDENT TASK - TODO 3. Red until WeatherCodeDescriber.describe(...) is written. */
class WeatherCodeDescriberTest {

    private final WeatherCodeDescriber describer = new WeatherCodeDescriber();

    @ParameterizedTest(name = "TODO 3: code {0} -> {1}")
    @CsvSource(delimiter = '|', textBlock = """
            0  | Clear sky
            1  | Mainly clear
            2  | Partly cloudy
            3  | Overcast
            45 | Fog
            48 | Depositing rime fog
            53 | Moderate drizzle
            57 | Dense freezing drizzle
            61 | Slight rain
            65 | Heavy rain
            67 | Heavy freezing rain
            75 | Heavy snowfall
            77 | Snow grains
            81 | Moderate rain showers
            86 | Heavy snow showers
            95 | Thunderstorm
            96 | Thunderstorm with slight hail
            97 | Heavy thunderstorm
            99 | Thunderstorm with heavy hail
            """)
    void documentedCodes(int code, String text) {
        assertThat(describer.describe(code)).isEqualTo(text);
    }

    @ParameterizedTest(name = "TODO 3: unknown code {0} uses the fallback")
    @CsvSource({"4", "42", "100", "-1"})
    @DisplayName("TODO 3: unknown codes")
    void unknownCodes(int code) {
        assertThat(describer.describe(code)).isEqualTo("Unknown weather (code " + code + ")");
    }
}
