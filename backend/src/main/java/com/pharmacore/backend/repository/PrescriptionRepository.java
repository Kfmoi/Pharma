package com.pharmacore.backend.repository;

import com.pharmacore.backend.domain.Prescription;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

    @Query("select p from Prescription p join fetch p.medication where p.patient.id = :patientId")
    List<Prescription> findByPatientId(Long patientId);

    @Query("select p from Prescription p join fetch p.medication where p.id = :id")
    Optional<Prescription> findByIdWithMedication(Long id);

    @Query("select count(p) from Prescription p where p.patient.pharmacy.id = :pharmacyId")
    long countByPharmacyId(Long pharmacyId);

    @Query("""
            select p.medication.name as name, count(p) as count
            from Prescription p
            where p.patient.pharmacy.id = :pharmacyId
            group by p.medication.name
            order by count(p) desc
            """)
    List<MedicationCountProjection> topMedications(Long pharmacyId, Pageable pageable);
}
