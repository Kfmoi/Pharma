package com.pharmacore.backend.dto;

import com.pharmacore.backend.domain.DosageSchedule;

public record DosageScheduleResponse(
        Long id,
        String frequency,
        String times,
        String notes
) {
    public static DosageScheduleResponse from(DosageSchedule d) {
        return new DosageScheduleResponse(d.getId(), d.getFrequency(), d.getTimes(), d.getNotes());
    }
}
