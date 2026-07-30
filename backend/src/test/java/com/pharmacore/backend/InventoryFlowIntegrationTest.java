package com.pharmacore.backend;

import tools.jackson.databind.ObjectMapper;
import com.pharmacore.backend.dto.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class InventoryFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void registerLoginCreateMedicationAndTrackInventory() throws Exception {
        String email = "pharmacist+" + UUID.randomUUID() + "@pharmacore.dev";

        RegisterRequest registerRequest = new RegisterRequest("Corner Drug Store", "Jamie Rivera", email, "password123");
        String registerJson = mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String token = objectMapper.readValue(registerJson, AuthResponse.class).token();

        LoginRequest loginRequest = new LoginRequest(email, "password123");
        mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk());

        MedicationRequest medicationRequest = new MedicationRequest("Ibuprofen 200mg", "0000-0000-01", "tablet", "200mg", "Acme Pharma");
        String medicationJson = mockMvc.perform(post("/api/medications")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(medicationRequest)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Long medicationId = objectMapper.readValue(medicationJson, MedicationResponse.class).id();

        InventoryBatchRequest batchRequest = new InventoryBatchRequest(medicationId, "LOT-1", 5, LocalDate.now().plusYears(1), 10);
        mockMvc.perform(post("/api/inventory")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(batchRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(5))
                .andExpect(jsonPath("$.lowStock").value(true));

        mockMvc.perform(get("/api/inventory")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].lotNumber").value("LOT-1"));

        mockMvc.perform(get("/api/inventory"))
                .andExpect(status().isUnauthorized());
    }
}
