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
class RbacAndAlertsIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String register(String pharmacyName) throws Exception {
        String email = "admin+" + UUID.randomUUID() + "@pharmacore.dev";
        RegisterRequest registerRequest = new RegisterRequest(pharmacyName, "Admin User", email, "password123");
        String json = mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readValue(json, AuthResponse.class).token();
    }

    @Test
    void technicianCannotCreatePrescriptionsOrManageUsers() throws Exception {
        String adminToken = register("RBAC Test Pharmacy");

        String techEmail = "tech+" + UUID.randomUUID() + "@pharmacore.dev";
        UserRequest techRequest = new UserRequest("Terry Tech", techEmail, "password123", com.pharmacore.backend.domain.Role.TECHNICIAN);
        mockMvc.perform(post("/api/users")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(techRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("TECHNICIAN"));

        LoginRequest loginRequest = new LoginRequest(techEmail, "password123");
        String loginJson = mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String techToken = objectMapper.readValue(loginJson, AuthResponse.class).token();

        // Technician can view users list? No - user management is admin-only.
        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + techToken))
                .andExpect(status().isForbidden());

        // Technician CAN manage inventory/medications/patients.
        String medJson = mockMvc.perform(post("/api/medications")
                        .header("Authorization", "Bearer " + techToken)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(new MedicationRequest("Test Med", null, "tablet", "10mg", null))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Long medicationId = objectMapper.readValue(medJson, MedicationResponse.class).id();

        String patientJson = mockMvc.perform(post("/api/patients")
                        .header("Authorization", "Bearer " + techToken)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(new PatientRequest("Test Patient", null, null, null, null))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Long patientId = objectMapper.readValue(patientJson, PatientResponse.class).id();

        // Technician CANNOT create a prescription.
        PrescriptionRequest rxRequest = new PrescriptionRequest(medicationId, "Dr. Who", "as directed", 30, 1, LocalDate.now(), null);
        mockMvc.perform(post("/api/patients/{patientId}/prescriptions", patientId)
                        .header("Authorization", "Bearer " + techToken)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(rxRequest)))
                .andExpect(status().isForbidden());

        // Admin can create the prescription instead.
        String rxJson = mockMvc.perform(post("/api/patients/{patientId}/prescriptions", patientId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(rxRequest)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Long prescriptionId = objectMapper.readValue(rxJson, PrescriptionResponse.class).id();

        // Technician cannot refill it either.
        mockMvc.perform(post("/api/prescriptions/{id}/refill", prescriptionId)
                        .header("Authorization", "Bearer " + techToken))
                .andExpect(status().isForbidden());

        // Admin refills it; refillsAllowed=1 so this exhausts refills and should trigger a REFILL_DUE alert.
        mockMvc.perform(post("/api/prescriptions/{id}/refill", prescriptionId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.refillsRemaining").value(0));

        mockMvc.perform(get("/api/alerts").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.type=='REFILL_DUE')]").isNotEmpty());
    }

    @Test
    void lowStockAndExpiringAlertsAreCreatedByScanAndCanBeResolved() throws Exception {
        String token = register("Alerts Test Pharmacy");

        String medJson = mockMvc.perform(post("/api/medications")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(new MedicationRequest("Alertable Med", null, "tablet", "5mg", null))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Long medicationId = objectMapper.readValue(medJson, MedicationResponse.class).id();

        // quantity (2) <= reorderThreshold (10) -> should trigger LOW_STOCK on scan.
        InventoryBatchRequest batchRequest = new InventoryBatchRequest(medicationId, "LOT-1", 2, LocalDate.now().plusDays(10), 10);
        String batchJson = mockMvc.perform(post("/api/inventory")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(batchRequest)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        String scanJson = mockMvc.perform(post("/api/alerts/scan").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.type=='LOW_STOCK')]").isNotEmpty())
                .andExpect(jsonPath("$[?(@.type=='EXPIRING')]").isNotEmpty())
                .andReturn().getResponse().getContentAsString();

        AlertResponse[] alerts = objectMapper.readValue(scanJson, AlertResponse[].class);
        Long alertId = java.util.Arrays.stream(alerts)
                .filter(a -> "LOW_STOCK".equals(a.type()))
                .findFirst().orElseThrow().id();

        mockMvc.perform(post("/api/alerts/{id}/resolve", alertId).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"));

        mockMvc.perform(get("/api/alerts").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id==" + alertId + ")]").isEmpty());
    }
}
