package com.pharmacore.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record PrescriptionRequest(
        @NotNull Long medicationId,
        String prescriberName,
        String dosageInstructions,
        @NotNull @Min(1) Integer quantity,
        @Min(0) Integer refillsAllowed,
        @NotNull LocalDate startDate,
        @Valid DosageScheduleRequest dosageSchedule
) {
}
