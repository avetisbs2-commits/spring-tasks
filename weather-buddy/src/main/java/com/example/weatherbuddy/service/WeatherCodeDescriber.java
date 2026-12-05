package com.example.weatherbuddy.service;

import com.example.weatherbuddy.exception.TaskNotImplementedException;
import org.springframework.stereotype.Component;

/**
 * Turns a WMO weather code from Open-Meteo into readable text.
 * The table is in the docs: https://open-meteo.com/en/docs (section "WMO Weather interpretation codes").
 */
@Component
public class WeatherCodeDescriber {

    public String describe(int weatherCode) {
        // TODO 3: Weather description.
        // Return the text from the Open-Meteo table, for example:
        //     0 -> "Clear sky"         3 -> "Overcast"        45 -> "Fog"
        //    61 -> "Slight rain"      63 -> "Moderate rain"   71 -> "Slight snowfall"
        //    95 -> "Thunderstorm"
        // Cover every code in the table (a switch expression works well).
        // Fallback for any other code:
        //     "Unknown weather (code " + weatherCode + ")"
        throw new TaskNotImplementedException(3, "weather description");
    }
}
