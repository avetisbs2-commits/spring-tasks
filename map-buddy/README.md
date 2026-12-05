# Map Buddy - Address Finder

A small Spring Boot app with a map. The user types an address and clicks **Search**, picks a result, and sees it on the map. The user can also click any point on the map and see its coordinates and address.

You learn to:

- read the documentation of a real external API and find the endpoints yourself,
- try requests in Postman or an HTTP client before you write Java,
- call the API with Spring `RestClient` and an API key,
- read its JSON into your own provider DTOs and map them to our DTOs,
- keep latitude and longitude in the right order,
- turn provider errors and timeouts into our application errors.

Everything except the Geoapify integration is finished: page, CSS, JavaScript, Leaflet map, controllers, service, validation, error handlers, HTTP client setup. You write **one class**: `GeoapifyGeocodingClient` (6 TODOs), plus your provider DTOs. You do not need to change the frontend.

## Tools and providers

- **Geoapify Geocoding API** for address search (forward geocoding) and reverse geocoding. Docs: <https://apidocs.geoapify.com/>
- **Geoapify map tiles** for the map pictures. Docs: <https://apidocs.geoapify.com/docs/maps/map-tiles/>
- **Leaflet** shows the map in the browser. Docs: <https://leafletjs.com/>
- Map data © OpenStreetMap contributors, © OpenMapTiles. The page always shows this attribution.

## Setup: two keys

The app uses **two different Geoapify keys**:

| Environment variable | Used by | Secret? |
|---|---|---|
| `GEOAPIFY_API_KEY` | our Spring backend, for geocoding | **Yes.** Never in HTML, JavaScript, JSON answers, logs, or Git. |
| `GEOAPIFY_TILE_API_KEY` | the browser, for map tiles only | No, the browser can see it. So restrict it. |

1. Create a free account at <https://myprojects.geoapify.com/> and create a project.
2. Create two API keys (or two projects): one for the backend, one for the browser.
3. For the browser key, add restrictions in the dashboard: allowed HTTP referrers / origins, for example `http://localhost:8088`.
4. Set the variables in the terminal before you start the app:

```bash
export GEOAPIFY_API_KEY=your-backend-key
export GEOAPIFY_TILE_API_KEY=your-browser-key
```

In IntelliJ: *Run → Edit Configurations → Environment variables*.

Without keys the app still starts. Without `GEOAPIFY_TILE_API_KEY` the map shows a setup message and no tiles (we do not fall back to other tile servers). Without `GEOAPIFY_API_KEY` Geoapify rejects the requests, and the page shows an error.

Never commit a real key.

## Start the app

The app uses port **8088**. It needs no database and no login.

```bash
cd map-buddy
mvn spring-boot:run
```

Or run `MapBuddyApplication` in IntelliJ. Then open <http://localhost:8088/>.

The map starts in Yerevan. Before you finish the TODOs, Search and map clicks show **"Integration not implemented yet"** (HTTP 501). This is not address data.

## Application flow

```text
Browser (index.html + js/app.js + Leaflet)
  |  map tiles  ------------------------------->  Geoapify tile server (browser key)
  |
  |  GET /api/search?text=Republic Square, Yerevan
  |  GET /api/reverse?latitude=40.1811&longitude=44.5136
  v
AddressApiController  (validation -> 400)
  -> AddressService   (empty list -> friendly message, no address -> "No address found")
  -> GeocodingClient  (interface)
  -> GeoapifyGeocodingClient   <-- YOUR TODOs 1-6
  -> Geoapify Geocoding API    (backend key)
```

The browser never calls the geocoding API. All address data goes through our backend. Try our endpoints in [requests.http](requests.http).

## Packages

All code is in `com.example.mapbuddy`.

| Package | What is inside |
|---|---|
| `config` | `GeoapifyProperties` (base URL, backend key, timeouts), `MapProperties` (tile key, style, start position), `HttpClientConfig` (the `RestClient`), `StartupCheck` (warns about missing keys) |
| `client` | `GeocodingClient` (interface, finished), `GeoapifyGeocodingClient` (**your TODOs**) |
| `dto` | our DTOs: `Location`, `SearchResponse`, `ReverseResponse` |
| `dto.provider` | **empty** - your Geoapify DTOs go here (TODO 2) |
| `service` | `AddressService` |
| `web` | `MapPageController`, `AddressApiController`, `ApiExceptionHandler` |
| `exception` | `ProviderException`, `ProviderTimeoutException`, `TaskNotImplementedException` |

Frontend: `templates/index.html`, `static/css/style.css`, `static/js/app.js`.

## What your client must return

Read the contract in `GeocodingClient`. In short:

- `search(text, limit)`: matching addresses in English, at most `limit`, as `List<Location>`. No match → empty list.
- `reverse(latitude, longitude)`: the address at the point as `Optional<Location>`. No address → `Optional.empty()`.
- `Location` = full formatted address, latitude, longitude, and optional city and country (`null` when missing).
- A result without coordinates is unusable provider data → `ProviderException`.
- Never invent an address.

You find the endpoint paths, parameter names, the way to send the key, and the response fields in the documentation. The tests check them against a fake Geoapify server.

## Coordinate order

This is a classic bug. Write down the order for each place:

| Where | Order |
|---|---|
| our `Location`, our API | latitude, longitude (named fields) |
| Leaflet | `[latitude, longitude]` |
| GeoJSON | `[longitude, latitude]` |
| Geoapify parameters and response fields | find out in the docs |

Yerevan is about **latitude 40.18, longitude 44.51**. If your result says latitude 44.51, you swapped them.

## Error behavior

The handlers are finished. Your client decides which exception is thrown (TODO 6).

| Case | `/api/search`, `/api/reverse` | Page |
|---|---|---|
| Invalid text or coordinates, missing parameter | 400 ProblemDetail | message from the backend |
| No search match | 200, `results: []` + friendly `message` | "No addresses found ..." |
| No address at the point | 200, `found: false`, `message: "No address found"` | "No address found" |
| Provider timeout | 504 | "Address service is too slow" |
| Other provider failure (4xx/5xx, wrong key, broken JSON, no coordinates, no connection) | 502 with a safe message | "Address service has a problem" |
| Unfinished TODO | 501 | "Integration not implemented yet" |

Error answers never contain the API key, the provider URL, or the provider's raw error body.

## Tests

```bash
cd map-buddy
mvn test
```

Tests need no internet and no real keys. `FakeGeoapifyServer` is a small local HTTP server. It records the real HTTP requests of your client, checks the `apiKey` (in tests: `test-backend-key`), and answers with JSON files from `src/test/resources/fixtures`. It answers in plain JSON for `format=json` and in GeoJSON otherwise, so you can choose the format. In tests the read timeout is 500 ms, so a slow fake answer tests the timeout.

At the start:

- **Green (reference, 17 tests):** `AddressApiTest` (API, service, validation, and errors with a mocked client), `MapPageTest` (page, map setup, attribution, key safety), `MissingKeysStartupTest`.
- **Red (your tasks, 22 tests):** `GeoapifySearchClientTest` (TODO 1-3), `GeoapifyReverseClientTest` (TODO 4-5), `GeoapifyErrorTest` (TODO 6), `AddressAcceptanceTest` (all TODOs through the whole app).

After all six TODOs, `mvn test` is green. Then start the app with your keys and try it in the browser.

## Student tasks

Use [TODO.md](TODO.md) as a checklist. Each task has a `TODO n` comment in `GeoapifyGeocodingClient` or `dto/provider/package-info.java`.
