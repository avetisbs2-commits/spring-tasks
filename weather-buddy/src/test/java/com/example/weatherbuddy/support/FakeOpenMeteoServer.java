package com.example.weatherbuddy.support;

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
 * A small local HTTP server that plays Open-Meteo in tests.
 * It uses only the JDK, answers with JSON fixtures, records every request,
 * and can wait before answering to test timeouts. No internet is needed.
 *
 * PROVIDED TEST CODE - students do not need to change it.
 */
public final class FakeOpenMeteoServer {

    public record RecordedRequest(String path, Map<String, String> query) {
    }

    private record Answer(int status, String body, Duration delay) {
    }

    private final HttpServer server;
    private final Map<String, Answer> answers = new ConcurrentHashMap<>();
    private final List<RecordedRequest> requests = new CopyOnWriteArrayList<>();

    public FakeOpenMeteoServer() {
        try {
            server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
        server.setExecutor(Executors.newCachedThreadPool(runnable -> {
            Thread thread = new Thread(runnable, "fake-open-meteo");
            thread.setDaemon(true);
            return thread;
        }));
        server.createContext("/", this::handle);
        server.start();
    }

    public String baseUrl() {
        return "http://127.0.0.1:" + server.getAddress().getPort();
    }

    /** Forget all answers and recorded requests. Call it before each test. */
    public void reset() {
        answers.clear();
        requests.clear();
    }

    public void respond(String path, int status, String body) {
        answers.put(path, new Answer(status, body, Duration.ZERO));
    }

    public void respondWithFixture(String path, String fixture) {
        respond(path, 200, fixture(fixture));
    }

    /** Answer only after the delay, so the client's read timeout fires first. */
    public void respondSlowly(String path, String fixture, Duration delay) {
        answers.put(path, new Answer(200, fixture(fixture), delay));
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

    public static String fixture(String name) {
        try (InputStream in = FakeOpenMeteoServer.class.getResourceAsStream("/fixtures/" + name)) {
            if (in == null) {
                throw new IllegalArgumentException("No fixture " + name);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        requests.add(new RecordedRequest(path, parseQuery(exchange.getRequestURI().getRawQuery())));

        Answer answer = answers.getOrDefault(path,
                new Answer(404, "{\"error\":true,\"reason\":\"No fake answer for " + path + "\"}", Duration.ZERO));
        try {
            Thread.sleep(answer.delay().toMillis());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }

        byte[] body = answer.body().getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        try (OutputStream out = exchange.getResponseBody()) {
            exchange.sendResponseHeaders(answer.status(), body.length);
            out.write(body);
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
