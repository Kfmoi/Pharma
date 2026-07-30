package com.pharmacore.backend.dto;

public record DrugLookupResponse(
        String name,
        String ndcCode,
        String form,
        String strength,
        String manufacturer
) {
}
