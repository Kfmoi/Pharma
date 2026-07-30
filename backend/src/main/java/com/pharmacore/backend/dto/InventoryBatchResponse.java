package com.pharmacore.backend.dto;

import com.pharmacore.backend.domain.InventoryBatch;

import java.time.LocalDate;

public record InventoryBatchResponse(
        Long id,
        MedicationResponse medication,
        String lotNumber,
        Integer quantity,
        LocalDate expirationDate,
        Integer reorderThreshold,
        boolean lowStock
) {
    public static InventoryBatchResponse from(InventoryBatch b) {
        return new InventoryBatchResponse(
                b.getId(),
                MedicationResponse.from(b.getMedication()),
                b.getLotNumber(),
                b.getQuantity(),
                b.getExpirationDate(),
                b.getReorderThreshold(),
                b.getQuantity() <= b.getReorderThreshold()
        );
    }
}
