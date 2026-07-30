package com.pharmacore.backend.dto;

import com.pharmacore.backend.domain.PatientNote;

import java.time.Instant;

public record PatientNoteResponse(
        Long id,
        String authorName,
        String category,
        String content,
        Instant createdAt
) {
    public static PatientNoteResponse from(PatientNote note) {
        return new PatientNoteResponse(
                note.getId(),
                note.getAuthor().getName(),
                note.getCategory().name(),
                note.getContent(),
                note.getCreatedAt()
        );
    }
}
