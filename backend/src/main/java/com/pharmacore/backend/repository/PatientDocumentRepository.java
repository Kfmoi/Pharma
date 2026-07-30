package com.pharmacore.backend.repository;

import com.pharmacore.backend.domain.PatientDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PatientDocumentRepository extends JpaRepository<PatientDocument, Long> {

    @Query("select d from PatientDocument d join fetch d.uploadedBy where d.patient.id = :patientId order by d.uploadedAt desc")
    List<PatientDocument> findByPatientIdOrderByUploadedAtDesc(Long patientId);

    @Query("select d from PatientDocument d join fetch d.patient p join fetch p.pharmacy where d.id = :id")
    Optional<PatientDocument> findByIdWithPatient(Long id);
}
