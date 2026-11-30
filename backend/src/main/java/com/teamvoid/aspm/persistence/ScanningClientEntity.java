// Stores one registered scanning client in the PostgreSQL scanning_clients table.
package com.teamvoid.aspm.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "scanning_clients")
public class ScanningClientEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "operating_system", nullable = false, length = 50)
    private String operatingSystem;

    @Column(name = "registered_at", nullable = false)
    private Instant registeredAt;

    public ScanningClientEntity() {
    }

    public ScanningClientEntity(UUID id, String name, String operatingSystem, Instant registeredAt) {
        this.id = id;
        this.name = name;
        this.operatingSystem = operatingSystem;
        this.registeredAt = registeredAt;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getOperatingSystem() {
        return operatingSystem;
    }

    public Instant getRegisteredAt() {
        return registeredAt;
    }
}
