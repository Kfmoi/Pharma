package com.pharmacore.backend.service;

import com.pharmacore.backend.domain.Patient;
import com.pharmacore.backend.domain.Pharmacy;
import com.pharmacore.backend.dto.PatientRequest;
import com.pharmacore.backend.repository.PatientRepository;
import com.pharmacore.backend.repository.PharmacyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final PharmacyRepository pharmacyRepository;

    public PatientService(PatientRepository patientRepository, PharmacyRepository pharmacyRepository) {
        this.patientRepository = patientRepository;
        this.pharmacyRepository = pharmacyRepository;
    }

    public List<Patient> listForPharmacy(Long pharmacyId) {
        return patientRepository.findByPharmacyId(pharmacyId);
    }

    @Transactional(readOnly = true)
    public Patient getForPharmacy(Long pharmacyId, Long patientId) {
        Patient patient = getById(patientId);
        if (!patient.getPharmacy().getId().equals(pharmacyId)) {
            throw new NoSuchElementException("Patient not found: " + patientId);
        }
        return patient;
    }

    public Patient getById(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Patient not found: " + id));
    }

    public Patient create(Long pharmacyId, PatientRequest request) {
        Pharmacy pharmacy = pharmacyRepository.findById(pharmacyId)
                .orElseThrow(() -> new NoSuchElementException("Pharmacy not found: " + pharmacyId));

        Patient patient = new Patient();
        patient.setPharmacy(pharmacy);
        applyRequest(patient, request);
        return patientRepository.save(patient);
    }

    public Patient update(Long pharmacyId, Long patientId, PatientRequest request) {
        Patient patient = getForPharmacy(pharmacyId, patientId);
        applyRequest(patient, request);
        return patientRepository.save(patient);
    }

    private void applyRequest(Patient patient, PatientRequest request) {
        patient.setName(request.name());
        patient.setDateOfBirth(request.dateOfBirth());
        patient.setAllergies(request.allergies());
        patient.setPhone(request.phone());
        patient.setEmail(request.email());
    }
}
