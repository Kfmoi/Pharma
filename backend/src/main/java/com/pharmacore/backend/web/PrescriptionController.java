package com.pharmacore.backend.web;

import com.pharmacore.backend.dto.PrescriptionRequest;
import com.pharmacore.backend.dto.PrescriptionResponse;
import com.pharmacore.backend.security.AppUserPrincipal;
import com.pharmacore.backend.service.PrescriptionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    public PrescriptionController(PrescriptionService prescriptionService) {
        this.prescriptionService = prescriptionService;
    }

    @GetMapping("/api/patients/{patientId}/prescriptions")
    public List<PrescriptionResponse> listForPatient(@AuthenticationPrincipal AppUserPrincipal principal,
                                                       @PathVariable Long patientId) {
        Long pharmacyId = principal.getUser().getPharmacy().getId();
        return prescriptionService.listForPatient(pharmacyId, patientId);
    }

    @PostMapping("/api/patients/{patientId}/prescriptions")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<PrescriptionResponse> create(@AuthenticationPrincipal AppUserPrincipal principal,
                                                         @PathVariable Long patientId,
                                                         @Valid @RequestBody PrescriptionRequest request) {
        Long pharmacyId = principal.getUser().getPharmacy().getId();
        return ResponseEntity.ok(prescriptionService.create(pharmacyId, patientId, request));
    }

    @GetMapping("/api/prescriptions/{id}")
    public PrescriptionResponse getById(@AuthenticationPrincipal AppUserPrincipal principal, @PathVariable Long id) {
        Long pharmacyId = principal.getUser().getPharmacy().getId();
        return prescriptionService.getForPharmacy(pharmacyId, id);
    }

    @PostMapping("/api/prescriptions/{id}/refill")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public PrescriptionResponse refill(@AuthenticationPrincipal AppUserPrincipal principal, @PathVariable Long id) {
        Long pharmacyId = principal.getUser().getPharmacy().getId();
        return prescriptionService.refill(pharmacyId, id);
    }
}
