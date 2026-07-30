package com.pharmacore.backend.web;

import com.pharmacore.backend.domain.DocumentType;
import com.pharmacore.backend.domain.PatientDocument;
import com.pharmacore.backend.dto.PatientDocumentResponse;
import com.pharmacore.backend.security.AppUserPrincipal;
import com.pharmacore.backend.service.PatientDocumentService;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/patients/{patientId}/documents")
public class PatientDocumentController {

    private final PatientDocumentService patientDocumentService;

    public PatientDocumentController(PatientDocumentService patientDocumentService) {
        this.patientDocumentService = patientDocumentService;
    }

    @GetMapping
    public List<PatientDocumentResponse> list(@AuthenticationPrincipal AppUserPrincipal principal, @PathVariable Long patientId) {
        Long pharmacyId = principal.getUser().getPharmacy().getId();
        return patientDocumentService.listForPatient(pharmacyId, patientId).stream().map(PatientDocumentResponse::from).toList();
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PatientDocumentResponse> upload(@AuthenticationPrincipal AppUserPrincipal principal,
                                                            @PathVariable Long patientId,
                                                            @RequestParam("type") DocumentType type,
                                                            @RequestParam("file") MultipartFile file) {
        Long pharmacyId = principal.getUser().getPharmacy().getId();
        var document = patientDocumentService.upload(pharmacyId, patientId, principal.getUser(), type, file);
        return ResponseEntity.ok(PatientDocumentResponse.from(document));
    }

    @GetMapping("/{documentId}/download")
    public ResponseEntity<InputStreamResource> download(@AuthenticationPrincipal AppUserPrincipal principal,
                                                          @PathVariable Long patientId,
                                                          @PathVariable Long documentId) {
        Long pharmacyId = principal.getUser().getPharmacy().getId();
        PatientDocument document = patientDocumentService.getForDownload(pharmacyId, patientId, documentId);
        InputStreamResource resource = new InputStreamResource(patientDocumentService.loadContent(document));

        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(document.getFilename(), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(MediaType.parseMediaType(
                        document.getContentType() != null ? document.getContentType() : "application/octet-stream"))
                .body(resource);
    }

    @DeleteMapping("/{documentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal AppUserPrincipal principal,
                                        @PathVariable Long patientId,
                                        @PathVariable Long documentId) {
        Long pharmacyId = principal.getUser().getPharmacy().getId();
        patientDocumentService.delete(pharmacyId, patientId, documentId);
        return ResponseEntity.noContent().build();
    }
}
