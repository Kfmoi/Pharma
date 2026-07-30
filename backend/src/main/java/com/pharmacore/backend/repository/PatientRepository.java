package com.pharmacore.backend.repository;

import com.pharmacore.backend.domain.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    List<Patient> findByPharmacyId(Long pharmacyId);

    long countByPharmacyId(Long pharmacyId);
}
