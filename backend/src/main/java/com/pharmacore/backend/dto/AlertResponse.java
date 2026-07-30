package com.pharmacore.backend.dto;

import com.pharmacore.backend.domain.Alert;

import java.time.Instant;

public record AlertResponse(
        Long id,
        String type,
        Long referenceId,
        String message,
        String status,
        Instant createdAt
) {
    public static AlertResponse from(Alert alert) {
        return new AlertResponse(
                alert.getId(),
                alert.getType().name(),
                alert.getReferenceId(),
                alert.getMessage(),
                alert.getStatus().name(),
                alert.getCreatedAt()
        );
    }
}
