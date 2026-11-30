package com.teamvoid.aspm.agent;

import java.util.Objects;
import java.util.UUID;

/** Proposed scan task/result REST calls. Validate route contracts with the backend team. */
public final class ClientScanApi {
    private final AspmRestClient api;
    private final UUID clientId;

    public ClientScanApi(AspmRestClient api, UUID clientId) {
        this.api = Objects.requireNonNull(api, "api");
        this.clientId = Objects.requireNonNull(clientId, "clientId");
    }

    /** Returns raw JSON until the team agrees on a task DTO/schema. */
    public String fetchAvailableTasks() {
        return api.get("/api/clients/" + clientId + "/tasks");
    }

    /** JSON must match the agreed results request schema and identify the assigned task. */
    public String submitResult(String resultJson) {
        if (resultJson == null || resultJson.isBlank()) {
            throw new IllegalArgumentException("resultJson must not be empty");
        }
        return api.postJson("/api/clients/" + clientId + "/results", resultJson);
    }
}
