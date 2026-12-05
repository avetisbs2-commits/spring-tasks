# Weather Buddy

A small Spring Boot app that calls a **public REST API**. The user types a city, picks the right place, and sees the current weather with a short tip.

You learn to:

- call another server with Spring `RestClient`,
- read its JSON into Java DTOs,
- combine provider data with your own application logic,
- handle timeouts and provider errors.

The HTML pages, CSS, city search, and error handlers are finished. You write the Java weather integration (5 TODOs).

## Start the app

The app uses port **8087**. It needs no database, no login, and no API key. It needs internet access to reach Open-Meteo.

```bash
cd weather-buddy
mvn spring-boot:run
```

Or run `WeatherBuddyApplication` in IntelliJ. Then open <http://localhost:8087/>.

City search works from the start. Before the TODOs, the weather page shows **"Not implemented yet"**. This is not weather data. The REST API answers `501 Not Implemented` in the same case.

## Request flow

```text
Browser  GET /search?name=Yerevan
  -> WeatherPageController -> LocationService -> GeocodingClient
  -> Open-Meteo GET /v1/search?name=Yerevan&count=10&language=en&format=json
  <- list of places (city, region, country, coordinates)

Browser  GET /weather?latitude=40.17765&longitude=44.5126&place=...
  -> WeatherPageController -> WeatherService
       -> WeatherClient          (TODO 1)  Open-Meteo GET /v1/forecast?...
       -> WeatherMapper          (TODO 2)  ForecastResponse -> CurrentWeather
       -> WeatherCodeDescriber   (TODO 3)  61 -> "Slight rain"
       -> RecommendationService  (TODO 4)  -> "Take an umbrella."
  <- page with temperature, precipitation, wind, condition, tip, time and time zone
```

The REST API uses the **same services**:

```text
GET /api/locations?name=Yerevan
GET /api/weather?latitude=40.18&longitude=44.51
```

The browser never calls Open-Meteo itself. Try the requests in [requests.http](requests.http).

## Packages

All code is in `com.example.weatherbuddy`.

| Package | What is inside |
|---|---|
| `config` | `OpenMeteoProperties` (base URLs, timeouts) and `HttpClientConfig` (two `RestClient` beans) |
| `client` | `GeocodingClient` (complete reference), `WeatherClient` (TODO 1), `ProviderErrorTranslator` (TODO 5) |
| `dto.provider` | JSON shape of Open-Meteo: `GeocodingResponse`, `GeocodingResult`, `ForecastResponse` |
| `dto` | Our own results: `LocationDto`, `CurrentWeather`, `WeatherReport` |
| `service` | `LocationService`, `LocationMapper` (complete reference), `WeatherService`, `WeatherMapper` (TODO 2), `WeatherCodeDescriber` (TODO 3), `RecommendationService` (TODO 4) |
| `web` | `WeatherPageController`, `WeatherApiController`, `PageExceptionHandler`, `ApiExceptionHandler` |
| `exception` | `ProviderException`, `ProviderTimeoutException`, `ProviderDataException`, `TaskNotImplementedException` |

Provider DTOs and our DTOs are separate on purpose. If Open-Meteo changes a field name, only the provider DTO and the mapper change. Our API stays the same.

Read `GeocodingClient` and `LocationMapper` first. They show the pattern for TODO 1 and TODO 2.

## Configuration

In `src/main/resources/application.properties`:

```properties
weather-buddy.open-meteo.geocoding-base-url=https://geocoding-api.open-meteo.com
weather-buddy.open-meteo.weather-base-url=https://api.open-meteo.com
weather-buddy.open-meteo.connect-timeout=3s
weather-buddy.open-meteo.read-timeout=5s
```

Timeouts are always finite: a slow provider must not block our app forever. Tests replace both URLs with a local fake server.

## Provider documentation

- City search: <https://open-meteo.com/en/docs/geocoding-api>
- Weather: <https://open-meteo.com/en/docs>
- Licence: <https://open-meteo.com/en/licence>

We use the free non-commercial endpoints. They need no API key. The data is under CC BY 4.0, so the page shows "Weather data by Open-Meteo.com" with a link. City data is based on GeoNames.

### City search response

`GET https://geocoding-api.open-meteo.com/v1/search?name=Yerevan&count=10&language=en&format=json`

| Field | Meaning |
|---|---|
| `results` | list of places. **Missing** when nothing matches. |
| `name` | place name |
| `latitude`, `longitude` | coordinates (WGS84) |
| `country` | country name |
| `admin1` | first-level region, for example a province. Can be missing. |
| `timezone` | for example `Asia/Yerevan` |

### Weather request (TODO 1)

```text
GET https://api.open-meteo.com/v1/forecast
    ?latitude=40.18&longitude=44.51
    &current=temperature_2m,precipitation,weather_code,wind_speed_10m
    &timezone=auto
    &temperature_unit=celsius&wind_speed_unit=kmh&precipitation_unit=mm
```

Sample response. **The weather values are illustrative only**; real values change every 15 minutes:

```json
{
  "latitude": 40.17843,
  "longitude": 44.466248,
  "utc_offset_seconds": 14400,
  "timezone": "Asia/Yerevan",
  "timezone_abbreviation": "GMT+4",
  "current_units": {
    "time": "iso8601", "interval": "seconds",
    "temperature_2m": "°C", "precipitation": "mm",
    "weather_code": "wmo code", "wind_speed_10m": "km/h"
  },
  "current": {
    "time": "2026-12-05T12:15", "interval": 900,
    "temperature_2m": 3.8, "precipitation": 0.4,
    "weather_code": 61, "wind_speed_10m": 12.6
  }
}
```

The fields you need:

| Field | Meaning |
|---|---|
| `current.temperature_2m` | air temperature 2 m above ground, in `current_units.temperature_2m` (°C) |
| `current.precipitation` | rain, showers, and snow in the time step before `current.time` (`interval`, here 900 s = 15 min), in mm |
| `current.wind_speed_10m` | wind speed 10 m above ground, in km/h |
| `current.weather_code` | WMO weather code, see the table "WMO Weather interpretation codes" in the docs |
| `current.time` | **local** time without offset, for example `2026-12-05T12:15` |
| `utc_offset_seconds` | offset of that local time: 14400 s = +04:00 |
| `timezone`, `timezone_abbreviation` | time zone name, for example `Asia/Yerevan`, `GMT+4` |
| `latitude`, `longitude` | center of the weather grid cell; can be a few km from the requested point |

On a bad request, Open-Meteo answers HTTP 400 with `{"error": true, "reason": "..."}`.

## Student tasks

Use [TODO.md](TODO.md) as a checklist. Each task has a `TODO n` comment in the code.

1. **Weather client** – `WeatherClient`: send the request above with the selected coordinates.
2. **Response mapping** – `WeatherMapper`: build `CurrentWeather` with values, units, and an `OffsetDateTime` from `current.time` + `utc_offset_seconds`. If a needed field is missing, throw `ProviderDataException`. Never use 0 for missing data.
3. **Weather description** – `WeatherCodeDescriber`: turn the WMO code into text from the docs table. Unknown codes: `Unknown weather (code 42)`.
4. **Recommendation** – `RecommendationService`. Classroom rules, checked in this order:
   1. precipitation > 0 mm → "Take an umbrella."
   2. temperature < 10 °C → "Wear a jacket."
   3. otherwise → "No umbrella or jacket needed."
5. **Error translation** – `ProviderErrorTranslator`: a timeout becomes `ProviderTimeoutException`; any other `RestClientException` becomes `ProviderException`. Both clients use it.

## Error behavior

The handlers in `web` are finished. When all TODOs are done:

| Case | REST API | HTML page |
|---|---|---|
| Invalid input (blank or 1-letter name, latitude 999, missing value) | 400 ProblemDetail | 400, "Please check your input" |
| No matching city | 200, `[]` | 200, "No city found" |
| Provider timeout | 504 | 504, "The weather service is too slow" |
| Other provider failure (4xx/5xx, broken JSON, missing data, no connection) | 502 | 502, "The weather service has a problem" |
| Unfinished TODO | 501 | 501, "Not implemented yet" |

A failure is never shown as an empty or invented result.

Note: before TODO 5, a provider failure in city search (for example no internet) also shows "Not implemented yet: TODO 5".

## Tests

```bash
cd weather-buddy
mvn test
```

Tests need no internet and no API key. `FakeOpenMeteoServer` is a small local HTTP server that answers with JSON files from `src/test/resources/fixtures`. So the tests check the real HTTP request (path and query parameters) and the real JSON reading. In tests the read timeout is 500 ms, so a slow fake answer tests the timeout.

At the start:

- **Green (reference):** `GeocodingClientTest`, `LocationApiTest`, `WeatherApiValidationTest`, and the five "Reference" tests in `WeatherPageTest`.
- **Red (your tasks):** `WeatherClientTest` (TODO 1), `WeatherMapperTest` (TODO 2), `WeatherCodeDescriberTest` (TODO 3), `RecommendationServiceTest` (TODO 4), `ProviderErrorTranslatorTest` (TODO 5), `WeatherApiTest`, and the two "TODO" tests in `WeatherPageTest`.

After all five TODOs, `mvn test` is green.
