package com.teamvoid.aspm.agent;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Objects;

/** Minimal HTTP transport for a scanning agent (Java 17, no extra dependencies). */
public final class AspmRestClient {
    private final URI server;
    private final HttpClient http;

    public AspmRestClient(String serverUrl) {
        Objects.requireNonNull(serverUrl, "serverUrl");
        String normalized = serverUrl.endsWith("/")
                ? serverUrl.substring(0, serverUrl.length() - 1) : serverUrl;
        this.server = URI.create(normalized);
        if (!("http".equalsIgnoreCase(server.getScheme()) || "https".equalsIgnoreCase(server.getScheme()))
                || server.getHost() == null || (server.getPath() != null && !server.getPath().isEmpty())) {
            throw new IllegalArgumentException("Expected server origin, e.g. http://localhost:8080");
        }
        this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    }

    public String get(String apiPath) {
        return send("GET", apiPath, null);
    }

    public String postJson(String apiPath, String body) {
        return send("POST", apiPath, Objects.requireNonNull(body, "body"));
    }

    public String patchJson(String apiPath, String body) {
        return send("PATCH", apiPath, Objects.requireNonNull(body, "body"));
    }

    private String send(String method, String apiPath, String body) {
        Objects.requireNonNull(apiPath, "apiPath");
        if (!apiPath.startsWith("/api/") || apiPath.contains("?") || apiPath.contains("#")) {
            throw new IllegalArgumentException("Expected a path starting with /api/");
        }
        URI url = URI.create(server.toString() + apiPath);
        HttpRequest.Builder req = HttpRequest.newBuilder(url)
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json");
        if (body == null) {
            req.GET();
        } else {
            req.header("Content-Type", "application/json")
                    .method(method, HttpRequest.BodyPublishers.ofString(body));
        }
        try {
            HttpResponse<String> response = http.send(req.build(), HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new HttpFailure(response.statusCode(), response.body());
            }
            return response.body();
        } catch (IOException ex) {
            throw new IllegalStateException("Could not communicate with ASPM server", ex);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Request interrupted", ex);
        }
    }

    public static final class HttpFailure extends RuntimeException {
        private final int status;
        public HttpFailure(int status, String responseBody) {
            super("ASPM returned HTTP " + status + ": " + responseBody);
            this.status = status;
        }
        public int status() { return status; }
    }
}
