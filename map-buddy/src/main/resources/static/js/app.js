/*
 * Map Buddy page logic.  PROVIDED - students do not need to change it.
 *
 * The browser talks ONLY to our Spring backend for addresses:
 *   GET /api/search?text=...                     -> { query, results: [Location], message }
 *   GET /api/reverse?latitude=...&longitude=...   -> { latitude, longitude, found, location, message }
 * Map tiles are loaded by Leaflet directly from Geoapify with the BROWSER tile key.
 *
 * COORDINATE ORDER: Leaflet uses [latitude, longitude] (L.latLng(lat, lng)).
 * Our API names both fields, so there is no guessing here: location.latitude, location.longitude.
 */
(function () {
    'use strict';

    const mapElement = document.getElementById('map');
    const settings = mapElement.dataset;

    const form = document.getElementById('search-form');
    const input = document.getElementById('search-text');
    const button = document.getElementById('search-button');
    const message = document.getElementById('message');
    const resultsList = document.getElementById('results');
    const pointBox = document.getElementById('point');
    const pointLat = document.getElementById('point-lat');
    const pointLon = document.getElementById('point-lon');
    const pointAddress = document.getElementById('point-address');

    // ---------- Map ----------

    // Leaflet: center is [latitude, longitude].
    const map = L.map(mapElement).setView(
        [Number(settings.startLat), Number(settings.startLon)],
        Number(settings.startZoom));

    if (settings.tilesConfigured === 'true' && settings.tileKey) {
        // Geoapify raster tiles for Leaflet, see https://apidocs.geoapify.com/docs/maps/map-tiles/
        const style = encodeURIComponent(settings.tileStyle);
        const key = encodeURIComponent(settings.tileKey);
        const tileUrl = L.Browser.retina
            ? 'https://maps.geoapify.com/v1/tile/' + style + '/{z}/{x}/{y}@2x.png?apiKey=' + key
            : 'https://maps.geoapify.com/v1/tile/' + style + '/{z}/{x}/{y}.png?apiKey=' + key;
        L.tileLayer(tileUrl, {
            maxZoom: 20,
            attribution: 'Powered by <a href="https://www.geoapify.com/" target="_blank">Geoapify</a> | '
                + '<a href="https://openmaptiles.org/" target="_blank">© OpenMapTiles</a> '
                + '<a href="https://www.openstreetmap.org/copyright" target="_blank">© OpenStreetMap</a> contributors'
        }).addTo(map);
    }
    // No tile key: no tiles at all (no silent fallback to other tile servers).
    // The page shows a setup message; markers and clicks still work.

    const resultLayer = L.layerGroup().addTo(map);
    let clickMarker = null;

    // ---------- Helpers ----------

    function showMessage(kind, title, text) {
        message.hidden = false;
        message.className = 'message' + (kind ? ' ' + kind : '');
        message.replaceChildren();
        if (title) {
            const strong = document.createElement('strong');
            strong.textContent = title;
            message.appendChild(strong);
        }
        if (text) {
            message.appendChild(document.createTextNode(text));
        }
    }

    function hideMessage() {
        message.hidden = true;
        message.replaceChildren();
    }

    function formatCoordinate(value) {
        return Number(value).toFixed(6);
    }

    /** Calls our backend. Returns the JSON body, or throws an Error with title/detail. */
    async function getJson(url) {
        let response;
        try {
            response = await fetch(url, {headers: {'Accept': 'application/json'}});
        } catch (networkError) {
            throw {kind: 'error', title: 'Server not reachable', detail: 'Is Map Buddy still running?'};
        }
        const body = await response.json().catch(() => ({}));
        if (response.ok) {
            return body;
        }
        if (response.status === 501) {
            throw {kind: 'todo', title: 'Integration not implemented yet',
                detail: (body.detail || '') + ' See TODO.md.'};
        }
        throw {kind: 'error', title: body.title || 'Error ' + response.status, detail: body.detail || ''};
    }

    function describe(location) {
        return [location.city, location.country].filter(Boolean).join(', ');
    }

    // ---------- Search (explicit button, no autocomplete) ----------

    form.addEventListener('submit', async function (event) {
        event.preventDefault();
        const text = input.value.trim();
        if (text.length < 2) {
            showMessage('error', 'Please check your input', 'Address must have 2 to 200 characters.');
            return;
        }

        button.disabled = true;
        showMessage('', null, 'Searching...');
        resultsList.replaceChildren();
        resultLayer.clearLayers();

        try {
            const data = await getJson('/api/search?text=' + encodeURIComponent(text));
            if (data.results.length === 0) {
                showMessage('', null, data.message || 'No addresses found.');
                return;
            }
            hideMessage();
            showResults(data.results);
        } catch (error) {
            showMessage(error.kind, error.title, error.detail);
        } finally {
            button.disabled = false;
        }
    });

    function showResults(locations) {
        locations.forEach(function (location, index) {
            const item = document.createElement('li');
            item.tabIndex = 0;

            const address = document.createElement('div');
            address.className = 'address';
            address.textContent = location.address;
            item.appendChild(address);

            const details = document.createElement('div');
            details.className = 'details';
            const place = describe(location);
            details.textContent = (place ? place + ' · ' : '')
                + formatCoordinate(location.latitude) + ', ' + formatCoordinate(location.longitude);
            item.appendChild(details);

            item.addEventListener('click', function () { select(location, item); });
            item.addEventListener('keydown', function (event) {
                if (event.key === 'Enter' || event.key === ' ') {
                    event.preventDefault();
                    select(location, item);
                }
            });
            resultsList.appendChild(item);

            if (index === 0) {
                select(location, item);
            }
        });
    }

    function select(location, item) {
        resultsList.querySelectorAll('li').forEach(li => li.classList.remove('selected'));
        item.classList.add('selected');

        resultLayer.clearLayers();
        // Leaflet: [latitude, longitude]
        const marker = L.marker([location.latitude, location.longitude]).addTo(resultLayer);
        marker.bindPopup(popupContent(location.address, location.latitude, location.longitude)).openPopup();
        map.setView([location.latitude, location.longitude], Math.max(map.getZoom(), 16));
    }

    function popupContent(title, latitude, longitude) {
        const box = document.createElement('div');
        const strong = document.createElement('strong');
        strong.textContent = title;
        box.appendChild(strong);
        box.appendChild(document.createElement('br'));
        box.appendChild(document.createTextNode(formatCoordinate(latitude) + ', ' + formatCoordinate(longitude)));
        return box;
    }

    // ---------- Map click -> reverse geocoding ----------

    map.on('click', async function (event) {
        const latitude = event.latlng.lat;
        const longitude = event.latlng.lng;

        pointBox.hidden = false;
        pointLat.textContent = formatCoordinate(latitude);
        pointLon.textContent = formatCoordinate(longitude);
        pointAddress.textContent = 'Looking up the address...';

        if (clickMarker) {
            clickMarker.remove();
        }
        clickMarker = L.circleMarker([latitude, longitude], {radius: 8, color: '#dc2626'}).addTo(map);

        try {
            const data = await getJson('/api/reverse?latitude=' + encodeURIComponent(latitude)
                + '&longitude=' + encodeURIComponent(longitude));
            const title = data.found ? data.location.address : (data.message || 'No address found');
            pointAddress.textContent = title;
            clickMarker.bindPopup(popupContent(title, latitude, longitude)).openPopup();
        } catch (error) {
            pointAddress.textContent = error.title;
            clickMarker.bindPopup(popupContent(error.title, latitude, longitude)).openPopup();
            showMessage(error.kind, error.title, error.detail);
        }
    });
})();
