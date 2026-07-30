package com.pharmacore.backend.service;

import com.pharmacore.backend.domain.*;
import com.pharmacore.backend.repository.AlertRepository;
import com.pharmacore.backend.repository.InventoryBatchRepository;
import com.pharmacore.backend.repository.PharmacyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class AlertService {

    private static final int EXPIRING_SOON_DAYS = 30;

    private final AlertRepository alertRepository;
    private final InventoryBatchRepository inventoryBatchRepository;
    private final PharmacyRepository pharmacyRepository;

    public AlertService(AlertRepository alertRepository,
                         InventoryBatchRepository inventoryBatchRepository,
                         PharmacyRepository pharmacyRepository) {
        this.alertRepository = alertRepository;
        this.inventoryBatchRepository = inventoryBatchRepository;
        this.pharmacyRepository = pharmacyRepository;
    }

    public List<Alert> listOpen(Long pharmacyId) {
        return alertRepository.findByPharmacyIdAndStatusOrderByCreatedAtDesc(pharmacyId, AlertStatus.OPEN);
    }

    @Transactional
    public Alert resolve(Long pharmacyId, Long alertId) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new NoSuchElementException("Alert not found: " + alertId));
        if (!alert.getPharmacy().getId().equals(pharmacyId)) {
            throw new NoSuchElementException("Alert not found: " + alertId);
        }
        alert.setStatus(AlertStatus.RESOLVED);
        alert.setResolvedAt(java.time.Instant.now());
        return alertRepository.save(alert);
    }

    @Transactional
    public void scanAllPharmacies() {
        for (Pharmacy pharmacy : pharmacyRepository.findAll()) {
            scanPharmacy(pharmacy.getId());
        }
    }

    @Transactional
    public void scanPharmacy(Long pharmacyId) {
        LocalDate today = LocalDate.now();
        LocalDate expiringCutoff = today.plusDays(EXPIRING_SOON_DAYS);

        for (InventoryBatch batch : inventoryBatchRepository.findByPharmacyId(pharmacyId)) {
            if (batch.getQuantity() <= batch.getReorderThreshold()) {
                createIfAbsent(pharmacyId, AlertType.LOW_STOCK, batch.getId(),
                        "%s is low on stock (%d remaining, reorder at %d)".formatted(
                                batch.getMedication().getName(), batch.getQuantity(), batch.getReorderThreshold()));
            }
            LocalDate expiration = batch.getExpirationDate();
            if (expiration != null && !expiration.isBefore(today) && !expiration.isAfter(expiringCutoff)) {
                createIfAbsent(pharmacyId, AlertType.EXPIRING, batch.getId(),
                        "%s (lot %s) expires on %s".formatted(
                                batch.getMedication().getName(),
                                batch.getLotNumber() != null ? batch.getLotNumber() : "n/a",
                                expiration));
            }
        }
    }

    @Transactional
    public void createRefillExhaustedAlert(Prescription prescription) {
        createIfAbsent(prescription.getPatient().getPharmacy().getId(), AlertType.REFILL_DUE, prescription.getId(),
                "%s has no refills remaining for %s".formatted(
                        prescription.getPatient().getName(), prescription.getMedication().getName()));
    }

    private void createIfAbsent(Long pharmacyId, AlertType type, Long referenceId, String message) {
        boolean exists = alertRepository
                .findByPharmacyIdAndTypeAndReferenceIdAndStatus(pharmacyId, type, referenceId, AlertStatus.OPEN)
                .isPresent();
        if (exists) {
            return;
        }
        Pharmacy pharmacy = pharmacyRepository.findById(pharmacyId)
                .orElseThrow(() -> new NoSuchElementException("Pharmacy not found: " + pharmacyId));
        Alert alert = new Alert();
        alert.setPharmacy(pharmacy);
        alert.setType(type);
        alert.setReferenceId(referenceId);
        alert.setMessage(message);
        alertRepository.save(alert);
    }
}
