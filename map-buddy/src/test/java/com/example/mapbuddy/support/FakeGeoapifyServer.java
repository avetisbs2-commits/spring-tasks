package com.example.mapbuddy.support;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;

/**
 * A small local HTTP server that plays Geoapify in tests. Only the JDK, no internet.
 *
 *  - It records every request (path + decoded query parameters).
 *  - Like the real API, it answers 401 when the apiKey query parameter is wrong or missing.
 *  - A "fixture" answer has two files: NAME.json (for format=json) and NAME.geojson
 *    (for format=geojson or no format, the Geoapify default). So both response formats work.
 *  - It can wait before answering, to test timeouts.
 *
 * PROVIDED TEST CODE - students do not need to change it.
 */
public final class FakeGeoapifyServer {

    public static final String API_KEY = "test-backend-key";

    public record RecordedRequest(String path, Map<String, String> query) {
    }

    private record Answer(int status, String fixtureOrBody, boolean fixture, Duration delay) {
    }

    private final HttpServer server;
    private final Map<String, Answer> answers = new ConcurrentHashMap<>();
    private final List<RecordedRequest> requests = new CopyOnWriteArrayList<>();

    public FakeGeoapifyServer() {
        try {
            server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
        server.setExecutor(Executors.newCachedThreadPool(runnable -> {
            Thread thread = new Thread(runnable, "fake-geoapify");
            thread.setDaemon(true);
            return thread;
        }));
        server.createContext("/", this::handle);
        server.start();
    }

    public String baseUrl() {
        return "http://127.0.0.1:" + server.getAddress().getPort();
    }

    /** Forget all answers and recorded requests. Called before each test. */
    public void reset() {
        answers.clear();
        requests.clear();
    }

    /** 200 with fixtures/NAME.json or fixtures/NAME.geojson, depending on the format parameter. */
    public void respondWithFixture(String path, String name) {
        answers.put(path, new Answer(200, name, true, Duration.ZERO));
    }

    /** Any status with a raw body (same body for every format). */
    public void respond(String path, int status, String body) {
        answers.put(path, new Answer(status, body, false, Duration.ZERO));
    }

    /** Answer only after the delay, so the client's read timeout fires first. */
    public void respondSlowly(String path, String name, Duration delay) {
        answers.put(path, new Answer(200, name, true, delay));
    }

    public List<RecordedRequest> requests() {
        return List.copyOf(requests);
    }

    public RecordedRequest onlyRequest() {
        if (requests.size() != 1) {
            throw new AssertionError("Expected exactly 1 request to the provider, but got " + requests.size()
                    + ": " + requests);
        }
        return requests.get(0);
    }

    public static String fixture(String fileName) {
        try (InputStream in = FakeGeoapifyServer.class.getResourceAsStream("/fixtures/" + fileName)) {
            if (in == null) {
                throw new IllegalArgumentException("No fixture " + fileName);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        Map<String, String> query = parseQuery(exchange.getRequestURI().getRawQuery());
        requests.add(new RecordedRequest(path, query));

        int status;
        String body;
        Answer answer = answers.get(path);
        if (answer == null) {
            status = 404;
            body = "{\"statusCode\":404,\"error\":\"Not Found\",\"message\":\"No fake answer for " + path + "\"}";
        } else if (!API_KEY.equals(query.get("apiKey"))) {
            status = 401;
            body = fixture("error-401.json");
        } else if (answer.fixture()) {
            String format = query.getOrDefault("format", "geojson");
            if (format.equals("json")) {
                status = 200;
                body = fixture(answer.fixtureOrBody() + ".json");
            } else if (format.equals("geojson")) {
                status = 200;
                body = fixture(answer.fixtureOrBody() + ".geojson");
            } else {
                status = 400;
                body = "{\"statusCode\":400,\"error\":\"Bad Request\",\"message\":\"Tests support format=json or geojson\"}";
            }
        } else {
            status = answer.status();
            body = answer.fixtureOrBody();
        }

        if (answer != null && !answer.delay().isZero()) {
            try {
                Thread.sleep(answer.delay().toMillis());
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
        }

        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        try (OutputStream out = exchange.getResponseBody()) {
            exchange.sendResponseHeaders(status, bytes.length);
            out.write(bytes);
        } catch (IOException ignored) {
            // The client gave up (timeout test). Nothing to do.
        }
    }

    private static Map<String, String> parseQuery(String rawQuery) {
        Map<String, String> query = new LinkedHashMap<>();
        if (rawQuery == null || rawQuery.isEmpty()) {
            return query;
        }
        for (String pair : rawQuery.split("&")) {
            int equals = pair.indexOf('=');
            String key = equals < 0 ? pair : pair.substring(0, equals);
            String value = equals < 0 ? "" : pair.substring(equals + 1);
            query.put(URLDecoder.decode(key, StandardCharsets.UTF_8), URLDecoder.decode(value, StandardCharsets.UTF_8));
        }
        return query;
    }
}
