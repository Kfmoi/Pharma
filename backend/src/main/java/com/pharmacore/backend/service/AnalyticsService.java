package com.pharmacore.backend.service;

import com.pharmacore.backend.domain.AlertStatus;
import com.pharmacore.backend.dto.AnalyticsSummaryResponse;
import com.pharmacore.backend.repository.AlertRepository;
import com.pharmacore.backend.repository.InventoryBatchRepository;
import com.pharmacore.backend.repository.PatientRepository;
import com.pharmacore.backend.repository.PrescriptionRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class AnalyticsService {

    private static final int TOP_MEDICATIONS_LIMIT = 5;

    private final PatientRepository patientRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final InventoryBatchRepository inventoryBatchRepository;
    private final AlertRepository alertRepository;

    public AnalyticsService(PatientRepository patientRepository,
                             PrescriptionRepository prescriptionRepository,
                             InventoryBatchRepository inventoryBatchRepository,
                             AlertRepository alertRepository) {
        this.patientRepository = patientRepository;
        this.prescriptionRepository = prescriptionRepository;
        this.inventoryBatchRepository = inventoryBatchRepository;
        this.alertRepository = alertRepository;
    }

    public AnalyticsSummaryResponse summary(Long pharmacyId) {
        var topMedications = prescriptionRepository.topMedications(pharmacyId, PageRequest.of(0, TOP_MEDICATIONS_LIMIT))
                .stream()
                .map(p -> new AnalyticsSummaryResponse.MedicationCount(p.getName(), p.getCount()))
                .toList();

        return new AnalyticsSummaryResponse(
                patientRepository.countByPharmacyId(pharmacyId),
                prescriptionRepository.countByPharmacyId(pharmacyId),
                inventoryBatchRepository.countByPharmacyId(pharmacyId),
                inventoryBatchRepository.countLowStock(pharmacyId),
                alertRepository.countByPharmacyIdAndStatus(pharmacyId, AlertStatus.OPEN),
                topMedications
        );
    }
}
