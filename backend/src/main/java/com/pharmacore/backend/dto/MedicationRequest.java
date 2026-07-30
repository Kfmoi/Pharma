package com.pharmacore.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record MedicationRequest(
        @NotBlank String name,
        String ndcCode,
        String form,
        String strength,
        String manufacturer
) {
}
