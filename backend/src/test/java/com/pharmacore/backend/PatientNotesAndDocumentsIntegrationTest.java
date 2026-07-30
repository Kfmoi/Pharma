package com.pharmacore.backend;

import com.pharmacore.backend.dto.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class PatientNotesAndDocumentsIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String register(String pharmacyName) throws Exception {
        String email = "user+" + UUID.randomUUID() + "@pharmacore.dev";
        RegisterRequest registerRequest = new RegisterRequest(pharmacyName, "Test User", email, "password123");
        String json = mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readValue(json, AuthResponse.class).token();
    }

    @Test
    void notesAndDocumentsFlowIsScopedToPharmacy() throws Exception {
        String tokenA = register("Notes Pharmacy A");
        String tokenB = register("Notes Pharmacy B");

        String patientJson = mockMvc.perform(post("/api/patients")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(new PatientRequest("Riley Doe", null, null, null, null))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Long patientId = objectMapper.readValue(patientJson, PatientResponse.class).id();

        // --- Notes ---
        PatientNoteRequest noteRequest = new PatientNoteRequest("Counseled patient on new dosage.", com.pharmacore.backend.domain.NoteCategory.COUNSELING);
        mockMvc.perform(post("/api/patients/{id}/notes", patientId)
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(noteRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.category").value("COUNSELING"))
                .andExpect(jsonPath("$.authorName").value("Test User"));

        mockMvc.perform(get("/api/patients/{id}/notes", patientId).header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].content").value("Counseled patient on new dosage."));

        // Pharmacy B cannot see pharmacy A's patient notes.
        mockMvc.perform(get("/api/patients/{id}/notes", patientId).header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());

        // --- Documents ---
        byte[] fileBytes = "%PDF-1.4 dummy content".getBytes(StandardCharsets.UTF_8);
        MockMultipartFile file = new MockMultipartFile("file", "lab-result.pdf", "application/pdf", fileBytes);

        String uploadJson = mockMvc.perform(multipart("/api/patients/{id}/documents", patientId)
                        .file(file)
                        .param("type", "LAB_RESULT")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("LAB_RESULT"))
                .andExpect(jsonPath("$.filename").value("lab-result.pdf"))
                .andReturn().getResponse().getContentAsString();
        Long documentId = objectMapper.readValue(uploadJson, PatientDocumentResponse.class).id();

        mockMvc.perform(get("/api/patients/{id}/documents", patientId).header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].filename").value("lab-result.pdf"));

        // Download and verify content round-trips exactly.
        var downloadResult = mockMvc.perform(get("/api/patients/{patientId}/documents/{documentId}/download", patientId, documentId)
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(header().exists("Content-Disposition"))
                .andReturn();
        org.junit.jupiter.api.Assertions.assertArrayEquals(fileBytes, downloadResult.getResponse().getContentAsByteArray());

        // Pharmacy B cannot download pharmacy A's document.
        mockMvc.perform(get("/api/patients/{patientId}/documents/{documentId}/download", patientId, documentId)
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());

        // Delete (ADMIN) then confirm it's gone.
        mockMvc.perform(delete("/api/patients/{patientId}/documents/{documentId}", patientId, documentId)
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/patients/{id}/documents", patientId).header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void rejectsUnsupportedFileType() throws Exception {
        String token = register("Reject Test Pharmacy");
        String patientJson = mockMvc.perform(post("/api/patients")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(new PatientRequest("Sam Roe", null, null, null, null))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Long patientId = objectMapper.readValue(patientJson, PatientResponse.class).id();

        MockMultipartFile exe = new MockMultipartFile("file", "malware.exe", "application/x-msdownload", "bad".getBytes());
        mockMvc.perform(multipart("/api/patients/{id}/documents", patientId)
                        .file(exe)
                        .param("type", "OTHER")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());
    }
}
