package com.pharmacore.backend.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public record PatientRequest(
        @NotBlank String name,
        LocalDate dateOfBirth,
        String allergies,
        String phone,
        String email
) {
}
