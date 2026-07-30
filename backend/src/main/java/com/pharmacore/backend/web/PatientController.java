package com.pharmacore.backend.web;

import com.pharmacore.backend.dto.PatientRequest;
import com.pharmacore.backend.dto.PatientResponse;
import com.pharmacore.backend.security.AppUserPrincipal;
import com.pharmacore.backend.service.PatientService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @GetMapping
    public List<PatientResponse> list(@AuthenticationPrincipal AppUserPrincipal principal) {
        Long pharmacyId = principal.getUser().getPharmacy().getId();
        return patientService.listForPharmacy(pharmacyId).stream().map(PatientResponse::from).toList();
    }

    @GetMapping("/{id}")
    public PatientResponse getById(@AuthenticationPrincipal AppUserPrincipal principal, @PathVariable Long id) {
        Long pharmacyId = principal.getUser().getPharmacy().getId();
        return PatientResponse.from(patientService.getForPharmacy(pharmacyId, id));
    }

    @PostMapping
    public ResponseEntity<PatientResponse> create(@AuthenticationPrincipal AppUserPrincipal principal,
                                                   @Valid @RequestBody PatientRequest request) {
        Long pharmacyId = principal.getUser().getPharmacy().getId();
        return ResponseEntity.ok(PatientResponse.from(patientService.create(pharmacyId, request)));
    }

    @PutMapping("/{id}")
    public PatientResponse update(@AuthenticationPrincipal AppUserPrincipal principal,
                                   @PathVariable Long id,
                                   @Valid @RequestBody PatientRequest request) {
        Long pharmacyId = principal.getUser().getPharmacy().getId();
        return PatientResponse.from(patientService.update(pharmacyId, id, request));
    }
}
