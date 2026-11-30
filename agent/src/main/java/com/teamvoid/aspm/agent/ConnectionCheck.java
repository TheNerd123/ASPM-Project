package com.teamvoid.aspm.agent;

/** Small connectivity check against the existing scanners list endpoint. */
public class ConnectionCheck {
    public static void main(String[] args) {
        String server = System.getenv().getOrDefault("ASPM_SERVER_URL", "http://localhost:8080");
        AspmRestClient client = new AspmRestClient(server);
        System.out.println(client.get("/api/scanners"));
    }
}
