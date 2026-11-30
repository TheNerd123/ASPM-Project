// Exposes POST /api/scanning-clients to register a client and GET to retrieve saved clients.
package com.teamvoid.aspm.api;

import com.teamvoid.aspm.persistence.ScanningClientEntity;
import com.teamvoid.aspm.service.ScanningClientService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/scanning-clients")
public class ScanningClientController {

    private final ScanningClientService service;

    public ScanningClientController(ScanningClientService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ScanningClientEntity register(@Valid @RequestBody RegisterScanningClientRequest request) {
        return service.register(request);
    }

    @GetMapping
    public List<ScanningClientEntity> clients() {
        return service.clients();
    }
}
