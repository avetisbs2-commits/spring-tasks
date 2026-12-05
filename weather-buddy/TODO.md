# Student checklist

Read [README.md](README.md) first. The numbers match the `TODO n` comments in the code.

- [ ] **TODO 1 – Weather client.** `client/WeatherClient.java`: call `GET /v1/forecast` with the coordinates, `current=temperature_2m,precipitation,weather_code,wind_speed_10m`, `timezone=auto`, `temperature_unit=celsius`, `wind_speed_unit=kmh`, `precipitation_unit=mm`. Test: `WeatherClientTest`.
- [ ] **TODO 2 – Response mapping.** `service/WeatherMapper.java`: map `ForecastResponse` to `CurrentWeather` with units and a timestamp with offset. Missing data → `ProviderDataException`. Test: `WeatherMapperTest`.
- [ ] **TODO 3 – Weather description.** `service/WeatherCodeDescriber.java`: WMO code → text from the Open-Meteo table; unknown → `Unknown weather (code N)`. Test: `WeatherCodeDescriberTest`.
- [ ] **TODO 4 – Recommendation.** `service/RecommendationService.java`: precipitation > 0 → umbrella; else below 10 °C → jacket; else nothing special. Test: `RecommendationServiceTest`.
- [ ] **TODO 5 – Error translation.** `client/ProviderErrorTranslator.java`: timeout → `ProviderTimeoutException` (504); other provider errors → `ProviderException` (502). Test: `ProviderErrorTranslatorTest`.
- [ ] Run `mvn test` in this folder. All tests should be green, including `WeatherApiTest` and `WeatherPageTest`.
- [ ] Start the app, open `http://localhost:8087/`, search for a city, and open its weather.
