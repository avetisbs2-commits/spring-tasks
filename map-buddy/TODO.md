# Student checklist

Read [README.md](README.md) first. The numbers match the `TODO n` comments in the code.

- [ ] **Read the docs.** Open <https://apidocs.geoapify.com/> and read about forward geocoding and reverse geocoding.
- [ ] **Find the details.** Write down: how the API key is sent, the two endpoints, the required parameters, the parameters for limit and language, the response format, and the response fields for address, city, country, latitude, and longitude.
- [ ] **Try it.** Call forward and reverse geocoding for Yerevan in Postman or an HTTP client with your own key. Compare the JSON with the files in `src/test/resources/fixtures`. Check the coordinate order.
- [ ] **TODO 1 – Address search call.** `GeoapifyGeocodingClient.search`: call the forward-geocoding endpoint with text, limit, English, and the key. Test: `GeoapifySearchClientTest`.
- [ ] **TODO 2 – Provider DTOs.** Create your Geoapify response records in `dto.provider`.
- [ ] **TODO 3 – Map search results.** Provider results → `List<Location>`; optional city/country stay `null`; no results → empty list; no coordinates → `ProviderException`. Test: `GeoapifySearchClientTest`.
- [ ] **TODO 4 – Reverse geocoding call.** `GeoapifyGeocodingClient.reverse`: call the reverse endpoint with the coordinates in the right order, English, one result, and the key. Test: `GeoapifyReverseClientTest`.
- [ ] **TODO 5 – Map the reverse result.** First result → `Optional.of(location)`; none → `Optional.empty()`. Test: `GeoapifyReverseClientTest`.
- [ ] **TODO 6 – Error translation.** `translateError`: timeout → `ProviderTimeoutException` (504); other failures → `ProviderException` (502). Safe messages only, no key. Test: `GeoapifyErrorTest`.
- [ ] Run `mvn test` in this folder. All tests should be green, including `AddressAcceptanceTest`.
- [ ] Set `GEOAPIFY_API_KEY` and `GEOAPIFY_TILE_API_KEY`, start the app, open `http://localhost:8088/`, search for an address, and click the map.
