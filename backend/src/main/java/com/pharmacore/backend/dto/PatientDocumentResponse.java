package com.pharmacore.backend.dto;

import com.pharmacore.backend.domain.PatientDocument;

import java.time.Instant;

public record PatientDocumentResponse(
        Long id,
        String type,
        String filename,
        String contentType,
        Long fileSize,
        String uploadedByName,
        Instant uploadedAt
) {
    public static PatientDocumentResponse from(PatientDocument document) {
        return new PatientDocumentResponse(
                document.getId(),
                document.getType().name(),
                document.getFilename(),
                document.getContentType(),
                document.getFileSize(),
                document.getUploadedBy().getName(),
                document.getUploadedAt()
        );
    }
}
