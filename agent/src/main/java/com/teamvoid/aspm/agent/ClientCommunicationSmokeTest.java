package com.teamvoid.aspm.agent;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

/** Dependency-free local mock HTTP tests for AP-164–166 client code. */
public final class ClientCommunicationSmokeTest {
    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        AtomicInteger requests = new AtomicInteger();
        UUID id = UUID.randomUUID();
        server.createContext("/api/", exchange -> {
            requests.incrementAndGet();
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();
            String requestBody = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            if (path.equals("/api/scanners") && method.equals("GET")) {
                respond(exchange, 200, "[]");
            } else if (path.equals("/api/clients/" + id + "/heartbeat") && method.equals("POST")
                    && requestBody.contains("ONLINE")) {
                respond(exchange, 200, "{\"status\":\"ONLINE\"}");
            } else if (path.equals("/api/clients/" + id + "/tasks") && method.equals("GET")) {
                respond(exchange, 200, "[]");
            } else if (path.equals("/api/clients/" + id + "/results") && method.equals("POST")
                    && requestBody.contains("taskId")) {
                respond(exchange, 202, "{\"accepted\":true}");
            } else {
                respond(exchange, 404, "{\"error\":\"not found\"}");
            }
        });
        server.start();
        try {
            AspmRestClient api = new AspmRestClient("http://127.0.0.1:" + server.getAddress().getPort());
            check("[]".equals(api.get("/api/scanners")), "GET scanner list");
            ClientHeartbeat heartbeat = new ClientHeartbeat(api, id);
            check(heartbeat.reportOnline().contains("ONLINE"), "heartbeat response");
            ClientScanApi scans = new ClientScanApi(api, id);
            check("[]".equals(scans.fetchAvailableTasks()), "task retrieval");
            check(scans.submitResult("{\"taskId\":\"example\"}").contains("true"), "result submit");
            try {
                api.get("/api/missing");
                throw new AssertionError("Missing endpoint should throw");
            } catch (AspmRestClient.HttpFailure ex) {
                check(ex.status() == 404, "HTTP error status preserved");
            }
            check(requests.get() == 5, "expected five HTTP requests");
            System.out.println("PASS: AP-164–166 agent HTTP smoke tests");
        } finally {
            server.stop(0);
        }
    }

    private static void check(boolean ok, String reason) {
        if (!ok) throw new AssertionError(reason);
    }

    private static void respond(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        try (var out = exchange.getResponseBody()) { out.write(bytes); }
    }
}
