package com.pharmacore.backend.dto;

import java.util.List;

public record AnalyticsSummaryResponse(
        long totalPatients,
        long totalPrescriptions,
        long totalInventoryBatches,
        long lowStockCount,
        long openAlertCount,
        List<MedicationCount> topMedications
) {
    public record MedicationCount(String name, long count) {
    }
}
