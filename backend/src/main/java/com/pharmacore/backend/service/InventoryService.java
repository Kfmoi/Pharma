package com.pharmacore.backend.service;

import com.pharmacore.backend.domain.InventoryBatch;
import com.pharmacore.backend.domain.Medication;
import com.pharmacore.backend.domain.Pharmacy;
import com.pharmacore.backend.dto.InventoryBatchRequest;
import com.pharmacore.backend.repository.InventoryBatchRepository;
import com.pharmacore.backend.repository.PharmacyRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class InventoryService {

    private final InventoryBatchRepository inventoryBatchRepository;
    private final PharmacyRepository pharmacyRepository;
    private final MedicationService medicationService;

    public InventoryService(InventoryBatchRepository inventoryBatchRepository,
                             PharmacyRepository pharmacyRepository,
                             MedicationService medicationService) {
        this.inventoryBatchRepository = inventoryBatchRepository;
        this.pharmacyRepository = pharmacyRepository;
        this.medicationService = medicationService;
    }

    public List<InventoryBatch> listForPharmacy(Long pharmacyId) {
        return inventoryBatchRepository.findByPharmacyId(pharmacyId);
    }

    public List<InventoryBatch> lowStockForPharmacy(Long pharmacyId) {
        return inventoryBatchRepository.findByPharmacyId(pharmacyId).stream()
                .filter(b -> b.getQuantity() <= b.getReorderThreshold())
                .toList();
    }

    public InventoryBatch create(Long pharmacyId, InventoryBatchRequest request) {
        Pharmacy pharmacy = pharmacyRepository.findById(pharmacyId)
                .orElseThrow(() -> new NoSuchElementException("Pharmacy not found: " + pharmacyId));
        Medication medication = medicationService.getById(request.medicationId());

        InventoryBatch batch = new InventoryBatch();
        batch.setPharmacy(pharmacy);
        batch.setMedication(medication);
        batch.setLotNumber(request.lotNumber());
        batch.setQuantity(request.quantity());
        batch.setExpirationDate(request.expirationDate());
        batch.setReorderThreshold(request.reorderThreshold() != null ? request.reorderThreshold() : 0);
        return inventoryBatchRepository.save(batch);
    }
}
