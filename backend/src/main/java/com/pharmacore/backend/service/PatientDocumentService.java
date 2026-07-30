package com.pharmacore.backend.service;

import com.pharmacore.backend.domain.DocumentType;
import com.pharmacore.backend.domain.Patient;
import com.pharmacore.backend.domain.PatientDocument;
import com.pharmacore.backend.domain.User;
import com.pharmacore.backend.repository.PatientDocumentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class PatientDocumentService {

    private final PatientDocumentRepository patientDocumentRepository;
    private final PatientService patientService;
    private final FileStorageService fileStorageService;

    public PatientDocumentService(PatientDocumentRepository patientDocumentRepository,
                                   PatientService patientService,
                                   FileStorageService fileStorageService) {
        this.patientDocumentRepository = patientDocumentRepository;
        this.patientService = patientService;
        this.fileStorageService = fileStorageService;
    }

    public List<PatientDocument> listForPatient(Long pharmacyId, Long patientId) {
        patientService.getForPharmacy(pharmacyId, patientId);
        return patientDocumentRepository.findByPatientIdOrderByUploadedAtDesc(patientId);
    }

    public PatientDocument upload(Long pharmacyId, Long patientId, User uploadedBy, DocumentType type, MultipartFile file) {
        Patient patient = patientService.getForPharmacy(pharmacyId, patientId);

        var stored = fileStorageService.store(pharmacyId, patientId, file);

        PatientDocument document = new PatientDocument();
        document.setPatient(patient);
        document.setUploadedBy(uploadedBy);
        document.setType(type);
        document.setFilename(sanitizeFilename(file.getOriginalFilename()));
        document.setStoragePath(stored.storagePath());
        document.setContentType(stored.contentType());
        document.setFileSize(stored.size());
        return patientDocumentRepository.save(document);
    }

    @Transactional(readOnly = true)
    public PatientDocument getForDownload(Long pharmacyId, Long patientId, Long documentId) {
        PatientDocument document = patientDocumentRepository.findByIdWithPatient(documentId)
                .orElseThrow(() -> new NoSuchElementException("Document not found: " + documentId));
        if (!document.getPatient().getId().equals(patientId)
                || !document.getPatient().getPharmacy().getId().equals(pharmacyId)) {
            throw new NoSuchElementException("Document not found: " + documentId);
        }
        return document;
    }

    public InputStream loadContent(PatientDocument document) {
        return fileStorageService.load(document.getStoragePath());
    }

    @Transactional
    public void delete(Long pharmacyId, Long patientId, Long documentId) {
        PatientDocument document = getForDownload(pharmacyId, patientId, documentId);
        fileStorageService.delete(document.getStoragePath());
        patientDocumentRepository.delete(document);
    }

    private String sanitizeFilename(String original) {
        if (original == null || original.isBlank()) {
            return "document";
        }
        String cleaned = original.replaceAll("[\\r\\n\\x00-\\x1F]", "").trim();
        return cleaned.length() > 255 ? cleaned.substring(0, 255) : cleaned;
    }
}
