package com.pharmacore.backend.repository;

import com.pharmacore.backend.domain.Alert;
import com.pharmacore.backend.domain.AlertStatus;
import com.pharmacore.backend.domain.AlertType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AlertRepository extends JpaRepository<Alert, Long> {
    List<Alert> findByPharmacyIdAndStatusOrderByCreatedAtDesc(Long pharmacyId, AlertStatus status);

    Optional<Alert> findByPharmacyIdAndTypeAndReferenceIdAndStatus(
            Long pharmacyId, AlertType type, Long referenceId, AlertStatus status);

    long countByPharmacyIdAndStatus(Long pharmacyId, AlertStatus status);
}
