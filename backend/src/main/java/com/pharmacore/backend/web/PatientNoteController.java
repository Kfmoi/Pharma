package com.pharmacore.backend.web;

import com.pharmacore.backend.dto.PatientNoteRequest;
import com.pharmacore.backend.dto.PatientNoteResponse;
import com.pharmacore.backend.security.AppUserPrincipal;
import com.pharmacore.backend.service.PatientNoteService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patients/{patientId}/notes")
public class PatientNoteController {

    private final PatientNoteService patientNoteService;

    public PatientNoteController(PatientNoteService patientNoteService) {
        this.patientNoteService = patientNoteService;
    }

    @GetMapping
    public List<PatientNoteResponse> list(@AuthenticationPrincipal AppUserPrincipal principal, @PathVariable Long patientId) {
        Long pharmacyId = principal.getUser().getPharmacy().getId();
        return patientNoteService.listForPatient(pharmacyId, patientId).stream().map(PatientNoteResponse::from).toList();
    }

    @PostMapping
    public ResponseEntity<PatientNoteResponse> create(@AuthenticationPrincipal AppUserPrincipal principal,
                                                        @PathVariable Long patientId,
                                                        @Valid @RequestBody PatientNoteRequest request) {
        Long pharmacyId = principal.getUser().getPharmacy().getId();
        var note = patientNoteService.create(pharmacyId, patientId, principal.getUser(), request);
        return ResponseEntity.ok(PatientNoteResponse.from(note));
    }
}
