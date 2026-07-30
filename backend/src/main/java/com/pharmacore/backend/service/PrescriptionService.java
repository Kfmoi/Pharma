package com.pharmacore.backend.service;

import com.pharmacore.backend.domain.DosageSchedule;
import com.pharmacore.backend.domain.Medication;
import com.pharmacore.backend.domain.Patient;
import com.pharmacore.backend.domain.Prescription;
import com.pharmacore.backend.dto.DosageScheduleRequest;
import com.pharmacore.backend.dto.DosageScheduleResponse;
import com.pharmacore.backend.dto.PrescriptionRequest;
import com.pharmacore.backend.dto.PrescriptionResponse;
import com.pharmacore.backend.repository.DosageScheduleRepository;
import com.pharmacore.backend.repository.PrescriptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final DosageScheduleRepository dosageScheduleRepository;
    private final PatientService patientService;
    private final MedicationService medicationService;
    private final AlertService alertService;

    public PrescriptionService(PrescriptionRepository prescriptionRepository,
                                DosageScheduleRepository dosageScheduleRepository,
                                PatientService patientService,
                                MedicationService medicationService,
                                AlertService alertService) {
        this.prescriptionRepository = prescriptionRepository;
        this.dosageScheduleRepository = dosageScheduleRepository;
        this.patientService = patientService;
        this.medicationService = medicationService;
        this.alertService = alertService;
    }

    public List<PrescriptionResponse> listForPatient(Long pharmacyId, Long patientId) {
        patientService.getForPharmacy(pharmacyId, patientId);
        return prescriptionRepository.findByPatientId(patientId).stream().map(this::toResponse).toList();
    }

    public PrescriptionResponse getForPharmacy(Long pharmacyId, Long prescriptionId) {
        Prescription prescription = getWithMedication(prescriptionId);
        patientService.getForPharmacy(pharmacyId, prescription.getPatient().getId());
        return toResponse(prescription);
    }

    @Transactional
    public PrescriptionResponse create(Long pharmacyId, Long patientId, PrescriptionRequest request) {
        Patient patient = patientService.getForPharmacy(pharmacyId, patientId);
        Medication medication = medicationService.getById(request.medicationId());

        Prescription prescription = new Prescription();
        prescription.setPatient(patient);
        prescription.setMedication(medication);
        prescription.setPrescriberName(request.prescriberName());
        prescription.setDosageInstructions(request.dosageInstructions());
        prescription.setQuantity(request.quantity());
        int refillsAllowed = request.refillsAllowed() != null ? request.refillsAllowed() : 0;
        prescription.setRefillsAllowed(refillsAllowed);
        prescription.setRefillsRemaining(refillsAllowed);
        prescription.setStartDate(request.startDate());
        prescription = prescriptionRepository.save(prescription);

        DosageSchedule dosageSchedule = null;
        if (request.dosageSchedule() != null) {
            dosageSchedule = createDosageSchedule(prescription, request.dosageSchedule());
        }

        return PrescriptionResponse.from(prescription, dosageSchedule != null ? DosageScheduleResponse.from(dosageSchedule) : null);
    }

    @Transactional
    public PrescriptionResponse refill(Long pharmacyId, Long prescriptionId) {
        Prescription prescription = getWithMedication(prescriptionId);
        patientService.getForPharmacy(pharmacyId, prescription.getPatient().getId());

        if (prescription.getRefillsRemaining() <= 0) {
            throw new IllegalStateException("No refills remaining for this prescription");
        }
        prescription.setRefillsRemaining(prescription.getRefillsRemaining() - 1);
        prescription = prescriptionRepository.save(prescription);

        if (prescription.getRefillsRemaining() == 0) {
            alertService.createRefillExhaustedAlert(prescription);
        }

        return toResponse(prescription);
    }

    private DosageSchedule createDosageSchedule(Prescription prescription, DosageScheduleRequest request) {
        DosageSchedule dosageSchedule = new DosageSchedule();
        dosageSchedule.setPrescription(prescription);
        dosageSchedule.setFrequency(request.frequency());
        dosageSchedule.setTimes(request.times());
        dosageSchedule.setNotes(request.notes());
        return dosageScheduleRepository.save(dosageSchedule);
    }

    private Prescription getWithMedication(Long id) {
        return prescriptionRepository.findByIdWithMedication(id)
                .orElseThrow(() -> new NoSuchElementException("Prescription not found: " + id));
    }

    private PrescriptionResponse toResponse(Prescription prescription) {
        DosageScheduleResponse dosageScheduleResponse = dosageScheduleRepository.findByPrescriptionId(prescription.getId())
                .map(DosageScheduleResponse::from)
                .orElse(null);
        return PrescriptionResponse.from(prescription, dosageScheduleResponse);
    }
}
