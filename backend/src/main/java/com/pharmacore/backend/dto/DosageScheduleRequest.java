package com.pharmacore.backend.dto;

public record DosageScheduleRequest(
        String frequency,
        String times,
        String notes
) {
}
