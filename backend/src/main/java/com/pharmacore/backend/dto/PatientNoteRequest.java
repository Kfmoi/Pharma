package com.pharmacore.backend.dto;

import com.pharmacore.backend.domain.NoteCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PatientNoteRequest(
        @NotBlank @Size(max = 4000) String content,
        NoteCategory category
) {
}
