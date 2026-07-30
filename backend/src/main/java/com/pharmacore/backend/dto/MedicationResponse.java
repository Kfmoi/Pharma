package com.pharmacore.backend.dto;

import com.pharmacore.backend.domain.Medication;

public record MedicationResponse(
        Long id,
        String name,
        String ndcCode,
        String form,
        String strength,
        String manufacturer
) {
    public static MedicationResponse from(Medication m) {
        return new MedicationResponse(m.getId(), m.getName(), m.getNdcCode(), m.getForm(), m.getStrength(), m.getManufacturer());
    }
}
