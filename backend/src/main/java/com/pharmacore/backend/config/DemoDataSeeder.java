package com.pharmacore.backend.config;

import com.pharmacore.backend.domain.Role;
import com.pharmacore.backend.dto.*;
import com.pharmacore.backend.repository.PharmacyRepository;
import com.pharmacore.backend.service.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DemoDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    private final boolean enabled;
    private final PharmacyRepository pharmacyRepository;
    private final AuthService authService;
    private final UserManagementService userManagementService;
    private final MedicationService medicationService;
    private final InventoryService inventoryService;
    private final PatientService patientService;
    private final PrescriptionService prescriptionService;

    public DemoDataSeeder(@Value("${app.demo-data.enabled:false}") boolean enabled,
                           PharmacyRepository pharmacyRepository,
                           AuthService authService,
                           UserManagementService userManagementService,
                           MedicationService medicationService,
                           InventoryService inventoryService,
                           PatientService patientService,
                           PrescriptionService prescriptionService) {
        this.enabled = enabled;
        this.pharmacyRepository = pharmacyRepository;
        this.authService = authService;
        this.userManagementService = userManagementService;
        this.medicationService = medicationService;
        this.inventoryService = inventoryService;
        this.patientService = patientService;
        this.prescriptionService = prescriptionService;
    }

    @Override
    public void run(String... args) {
        if (!enabled || pharmacyRepository.count() > 0) {
            return;
        }
        log.info("Seeding demo data...");

        AuthResponse admin = authService.register(new RegisterRequest(
                "Demo Pharmacy", "Dana Admin", "demo@pharmacore.dev", "password123"));
        Long pharmacyId = admin.pharmacyId();

        userManagementService.create(pharmacyId, new UserRequest(
                "Priya Pharmacist", "pharmacist@pharmacore.dev", "password123", Role.PHARMACIST));
        userManagementService.create(pharmacyId, new UserRequest(
                "Terry Technician", "tech@pharmacore.dev", "password123", Role.TECHNICIAN));

        var ibuprofen = medicationService.create(new MedicationRequest("Ibuprofen 200mg", "0000-0001-01", "tablet", "200mg", "Acme Pharma"));
        var amoxicillin = medicationService.create(new MedicationRequest("Amoxicillin 500mg", "0000-0001-02", "capsule", "500mg", "Acme Pharma"));
        var lisinopril = medicationService.create(new MedicationRequest("Lisinopril 10mg", "0000-0001-03", "tablet", "10mg", "Summit Labs"));
        var metformin = medicationService.create(new MedicationRequest("Metformin 500mg", "0000-0001-04", "tablet", "500mg", "Summit Labs"));

        inventoryService.create(pharmacyId, new InventoryBatchRequest(ibuprofen.getId(), "LOT-IBU-1", 250, LocalDate.now().plusYears(1), 50));
        inventoryService.create(pharmacyId, new InventoryBatchRequest(amoxicillin.getId(), "LOT-AMX-1", 8, LocalDate.now().plusDays(14), 20));
        inventoryService.create(pharmacyId, new InventoryBatchRequest(lisinopril.getId(), "LOT-LIS-1", 120, LocalDate.now().plusYears(2), 30));
        inventoryService.create(pharmacyId, new InventoryBatchRequest(metformin.getId(), "LOT-MET-1", 15, LocalDate.now().plusMonths(6), 25));

        var alex = patientService.create(pharmacyId, new PatientRequest("Alex Morgan", LocalDate.of(1990, 5, 1), "Penicillin", "555-0100", "alex@example.com"));
        var jordan = patientService.create(pharmacyId, new PatientRequest("Jordan Casey", LocalDate.of(1985, 11, 12), null, "555-0123", "jordan@example.com"));

        prescriptionService.create(pharmacyId, alex.getId(), new PrescriptionRequest(
                ibuprofen.getId(), "Dr. Chen", "1 tablet every 6 hours as needed", 30, 2, LocalDate.now().minusDays(10),
                new DosageScheduleRequest("as needed", null, "Take with food")));

        prescriptionService.create(pharmacyId, jordan.getId(), new PrescriptionRequest(
                lisinopril.getId(), "Dr. Patel", "1 tablet once daily", 90, 0, LocalDate.now().minusDays(30),
                new DosageScheduleRequest("once daily", "08:00", null)));

        log.info("Demo data seeded. Log in with demo@pharmacore.dev / password123 (or pharmacist@ / tech@, same password).");
    }
}
