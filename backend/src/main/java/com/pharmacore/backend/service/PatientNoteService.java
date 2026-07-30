package com.pharmacore.backend.service;

import com.pharmacore.backend.domain.NoteCategory;
import com.pharmacore.backend.domain.Patient;
import com.pharmacore.backend.domain.PatientNote;
import com.pharmacore.backend.domain.User;
import com.pharmacore.backend.dto.PatientNoteRequest;
import com.pharmacore.backend.repository.PatientNoteRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PatientNoteService {

    private final PatientNoteRepository patientNoteRepository;
    private final PatientService patientService;

    public PatientNoteService(PatientNoteRepository patientNoteRepository, PatientService patientService) {
        this.patientNoteRepository = patientNoteRepository;
        this.patientService = patientService;
    }

    public List<PatientNote> listForPatient(Long pharmacyId, Long patientId) {
        patientService.getForPharmacy(pharmacyId, patientId);
        return patientNoteRepository.findByPatientIdOrderByCreatedAtDesc(patientId);
    }

    public PatientNote create(Long pharmacyId, Long patientId, User author, PatientNoteRequest request) {
        Patient patient = patientService.getForPharmacy(pharmacyId, patientId);

        PatientNote note = new PatientNote();
        note.setPatient(patient);
        note.setAuthor(author);
        note.setCategory(request.category() != null ? request.category() : NoteCategory.GENERAL);
        note.setContent(request.content());
        return patientNoteRepository.save(note);
    }
}
