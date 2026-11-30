// Provides database save and retrieval operations for scanning clients.
package com.teamvoid.aspm.repository;

import com.teamvoid.aspm.persistence.ScanningClientEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface ScanningClientRepository extends JpaRepository<ScanningClientEntity, UUID> {
}
