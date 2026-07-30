package com.pharmacore.backend.repository;

import com.pharmacore.backend.domain.DosageSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DosageScheduleRepository extends JpaRepository<DosageSchedule, Long> {
    Optional<DosageSchedule> findByPrescriptionId(Long prescriptionId);
}
