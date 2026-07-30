package com.pharmacore.backend.service;

import com.pharmacore.backend.domain.Medication;
import com.pharmacore.backend.dto.MedicationRequest;
import com.pharmacore.backend.repository.MedicationRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class MedicationService {

    private final MedicationRepository medicationRepository;

    public MedicationService(MedicationRepository medicationRepository) {
        this.medicationRepository = medicationRepository;
    }

    public List<Medication> search(String query) {
        if (query == null || query.isBlank()) {
            return medicationRepository.findAll();
        }
        return medicationRepository.findByNameContainingIgnoreCase(query);
    }

    public Medication getById(Long id) {
        return medicationRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Medication not found: " + id));
    }

    public Medication create(MedicationRequest request) {
        Medication medication = new Medication();
        medication.setName(request.name());
        medication.setNdcCode(request.ndcCode());
        medication.setForm(request.form());
        medication.setStrength(request.strength());
        medication.setManufacturer(request.manufacturer());
        return medicationRepository.save(medication);
    }
}
