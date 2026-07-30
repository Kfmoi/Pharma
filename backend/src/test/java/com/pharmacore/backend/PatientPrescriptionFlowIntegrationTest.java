package com.pharmacore.backend;

import com.pharmacore.backend.dto.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class PatientPrescriptionFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createPatientPrescriptionAndTrackRefills() throws Exception {
        String email = "pharmacist+" + UUID.randomUUID() + "@pharmacore.dev";

        RegisterRequest registerRequest = new RegisterRequest("Corner Drug Store", "Jamie Rivera", email, "password123");
        String registerJson = mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String token = objectMapper.readValue(registerJson, AuthResponse.class).token();

        MedicationRequest medicationRequest = new MedicationRequest("Amoxicillin 500mg", "0000-0000-02", "capsule", "500mg", "Acme Pharma");
        String medicationJson = mockMvc.perform(post("/api/medications")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(medicationRequest)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Long medicationId = objectMapper.readValue(medicationJson, MedicationResponse.class).id();

        PatientRequest patientRequest = new PatientRequest("Alex Morgan", LocalDate.of(1990, 5, 1), "Penicillin", "555-0100", "alex@example.com");
        String patientJson = mockMvc.perform(post("/api/patients")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(patientRequest)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Long patientId = objectMapper.readValue(patientJson, PatientResponse.class).id();

        DosageScheduleRequest dosageScheduleRequest = new DosageScheduleRequest("twice daily", "08:00,20:00", "Take with food");
        PrescriptionRequest prescriptionRequest = new PrescriptionRequest(
                medicationId, "Dr. Smith", "Take one capsule twice daily", 30, 2, LocalDate.now(), dosageScheduleRequest);

        String prescriptionJson = mockMvc.perform(post("/api/patients/{patientId}/prescriptions", patientId)
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(prescriptionRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.refillsAllowed").value(2))
                .andExpect(jsonPath("$.refillsRemaining").value(2))
                .andExpect(jsonPath("$.dosageSchedule.frequency").value("twice daily"))
                .andReturn().getResponse().getContentAsString();
        Long prescriptionId = objectMapper.readValue(prescriptionJson, PrescriptionResponse.class).id();

        mockMvc.perform(get("/api/patients/{patientId}/prescriptions", patientId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].medication.name").value("Amoxicillin 500mg"));

        // First refill: 2 -> 1
        mockMvc.perform(post("/api/prescriptions/{id}/refill", prescriptionId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.refillsRemaining").value(1));

        // Second refill: 1 -> 0
        mockMvc.perform(post("/api/prescriptions/{id}/refill", prescriptionId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.refillsRemaining").value(0));

        // Third refill: blocked, no refills remaining
        mockMvc.perform(post("/api/prescriptions/{id}/refill", prescriptionId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isConflict());
    }
}
