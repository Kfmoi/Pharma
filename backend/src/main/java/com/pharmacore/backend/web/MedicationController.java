package com.pharmacore.backend.web;

import com.pharmacore.backend.dto.DrugLookupResponse;
import com.pharmacore.backend.dto.MedicationRequest;
import com.pharmacore.backend.dto.MedicationResponse;
import com.pharmacore.backend.service.DrugLookupService;
import com.pharmacore.backend.service.MedicationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medications")
public class MedicationController {

    private final MedicationService medicationService;
    private final DrugLookupService drugLookupService;

    public MedicationController(MedicationService medicationService, DrugLookupService drugLookupService) {
        this.medicationService = medicationService;
        this.drugLookupService = drugLookupService;
    }

    @GetMapping
    public List<MedicationResponse> search(@RequestParam(required = false) String q) {
        return medicationService.search(q).stream().map(MedicationResponse::from).toList();
    }

    @GetMapping("/lookup")
    public DrugLookupResponse lookup(@RequestParam String ndc) {
        return drugLookupService.lookupByNdc(ndc);
    }

    @GetMapping("/{id}")
    public MedicationResponse getById(@PathVariable Long id) {
        return MedicationResponse.from(medicationService.getById(id));
    }

    @PostMapping
    public ResponseEntity<MedicationResponse> create(@Valid @RequestBody MedicationRequest request) {
        return ResponseEntity.ok(MedicationResponse.from(medicationService.create(request)));
    }
}
