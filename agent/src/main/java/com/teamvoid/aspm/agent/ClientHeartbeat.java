package com.teamvoid.aspm.agent;

import java.util.Objects;
import java.util.UUID;

/** Proposed client heartbeat request; coordinate the route/JSON contract with AP-98. */
public final class ClientHeartbeat {
    private final AspmRestClient api;
    private final UUID clientId;

    public ClientHeartbeat(AspmRestClient api, UUID clientId) {
        this.api = Objects.requireNonNull(api, "api");
        this.clientId = Objects.requireNonNull(clientId, "clientId");
    }

    public String reportOnline() {
        // Client ID should come from the server's registration flow (AP-98).
        return api.postJson("/api/clients/" + clientId + "/heartbeat", "{\"status\":\"ONLINE\"}");
    }
}
