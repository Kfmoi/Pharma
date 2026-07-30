package com.pharmacore.backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record InventoryBatchRequest(
        @NotNull Long medicationId,
        String lotNumber,
        @NotNull @Min(0) Integer quantity,
        LocalDate expirationDate,
        @Min(0) Integer reorderThreshold
) {
}
