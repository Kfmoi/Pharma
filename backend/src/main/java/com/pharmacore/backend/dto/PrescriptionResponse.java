package com.pharmacore.backend.dto;

import com.pharmacore.backend.domain.Prescription;

import java.time.LocalDate;

public record PrescriptionResponse(
        Long id,
        Long patientId,
        MedicationResponse medication,
        String prescriberName,
        String dosageInstructions,
        Integer quantity,
        Integer refillsAllowed,
        Integer refillsRemaining,
        LocalDate startDate,
        DosageScheduleResponse dosageSchedule
) {
    public static PrescriptionResponse from(Prescription p, DosageScheduleResponse dosageSchedule) {
        return new PrescriptionResponse(
                p.getId(),
                p.getPatient().getId(),
                MedicationResponse.from(p.getMedication()),
                p.getPrescriberName(),
                p.getDosageInstructions(),
                p.getQuantity(),
                p.getRefillsAllowed(),
                p.getRefillsRemaining(),
                p.getStartDate(),
                dosageSchedule
        );
    }
}
