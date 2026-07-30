package com.pharmacore.backend.service;

import com.pharmacore.backend.dto.DrugLookupResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
public class DrugLookupService {

    private final RestClient restClient = RestClient.create("https://api.fda.gov");

    @SuppressWarnings("unchecked")
    public DrugLookupResponse lookupByNdc(String ndc) {
        Map<String, Object> response;
        try {
            response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/drug/ndc.json")
                            .queryParam("search", "product_ndc:\"%s\"".formatted(ndc))
                            .queryParam("limit", 1)
                            .build())
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {});
        } catch (HttpClientErrorException.NotFound ex) {
            throw new NoSuchElementException("No drug found for NDC: " + ndc);
        }

        List<Map<String, Object>> results = response != null ? (List<Map<String, Object>>) response.get("results") : null;
        if (results == null || results.isEmpty()) {
            throw new NoSuchElementException("No drug found for NDC: " + ndc);
        }

        Map<String, Object> result = results.get(0);
        String name = firstNonBlank((String) result.get("brand_name"), (String) result.get("generic_name"));
        String strength = extractStrength(result);
        String manufacturer = (String) result.get("labeler_name");
        String form = (String) result.get("dosage_form");
        String productNdc = (String) result.getOrDefault("product_ndc", ndc);

        return new DrugLookupResponse(name, productNdc, form, strength, manufacturer);
    }

    @SuppressWarnings("unchecked")
    private String extractStrength(Map<String, Object> result) {
        Object ingredients = result.get("active_ingredients");
        if (ingredients instanceof List<?> list && !list.isEmpty() && list.get(0) instanceof Map<?, ?> first) {
            Object strength = ((Map<String, Object>) first).get("strength");
            return strength != null ? strength.toString() : null;
        }
        return null;
    }

    private String firstNonBlank(String a, String b) {
        if (a != null && !a.isBlank()) return a;
        return b;
    }
}
