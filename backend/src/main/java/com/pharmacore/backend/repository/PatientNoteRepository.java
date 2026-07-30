package com.pharmacore.backend.repository;

import com.pharmacore.backend.domain.PatientNote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PatientNoteRepository extends JpaRepository<PatientNote, Long> {

    @Query("select n from PatientNote n join fetch n.author where n.patient.id = :patientId order by n.createdAt desc")
    List<PatientNote> findByPatientIdOrderByCreatedAtDesc(Long patientId);
}
