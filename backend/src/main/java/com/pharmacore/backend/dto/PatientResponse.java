package com.pharmacore.backend.dto;

import com.pharmacore.backend.domain.Patient;

import java.time.LocalDate;

public record PatientResponse(
        Long id,
        String name,
        LocalDate dateOfBirth,
        String allergies,
        String phone,
        String email
) {
    public static PatientResponse from(Patient p) {
        return new PatientResponse(p.getId(), p.getName(), p.getDateOfBirth(), p.getAllergies(), p.getPhone(), p.getEmail());
    }
}
