// Assigns each client a UUID, saves registrations, and retrieves saved clients.
package com.teamvoid.aspm.service;

import com.teamvoid.aspm.api.RegisterScanningClientRequest;
import com.teamvoid.aspm.persistence.ScanningClientEntity;
import com.teamvoid.aspm.repository.ScanningClientRepository;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class ScanningClientService {

    private final ScanningClientRepository repository;

    public ScanningClientService(ScanningClientRepository repository) {
        this.repository = repository;
    }

    public ScanningClientEntity register(RegisterScanningClientRequest request) {
        ScanningClientEntity client = new ScanningClientEntity(
                UUID.randomUUID(),
                request.name().trim(),
                request.operatingSystem().trim(),
                Instant.now()
        );
        return repository.save(client);
    }

    public List<ScanningClientEntity> clients() {
        return repository.findAll();
    }
}
