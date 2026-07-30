package com.pharmacore.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "application/pdf", "image/jpeg", "image/png", "image/jpg");
    private static final long MAX_FILE_SIZE_BYTES = 10L * 1024 * 1024;

    private final Path baseDir;

    public FileStorageService(@Value("${app.storage.documents-dir:./data/documents}") String documentsDir) {
        this.baseDir = Path.of(documentsDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(baseDir);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not create document storage directory: " + baseDir, e);
        }
    }

    public record StoredFile(String storagePath, String contentType, long size) {
    }

    public StoredFile store(Long pharmacyId, Long patientId, MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new IllegalArgumentException("File exceeds the 10MB size limit");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("Unsupported file type: " + contentType);
        }

        String extension = extractExtension(file.getOriginalFilename());
        String storedName = UUID.randomUUID() + extension;
        String relativePath = pharmacyId + "/" + patientId + "/" + storedName;

        Path destination = resolveSafe(relativePath);
        try {
            Files.createDirectories(destination.getParent());
            file.transferTo(destination);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to store file", e);
        }

        return new StoredFile(relativePath, contentType, file.getSize());
    }

    public InputStream load(String relativePath) {
        try {
            return Files.newInputStream(resolveSafe(relativePath));
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read stored file: " + relativePath, e);
        }
    }

    public void delete(String relativePath) {
        try {
            Files.deleteIfExists(resolveSafe(relativePath));
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to delete stored file: " + relativePath, e);
        }
    }

    private Path resolveSafe(String relativePath) {
        Path resolved = baseDir.resolve(relativePath).normalize();
        if (!resolved.startsWith(baseDir)) {
            throw new IllegalArgumentException("Invalid storage path");
        }
        return resolved;
    }

    private String extractExtension(String originalFilename) {
        if (originalFilename == null) return "";
        int dot = originalFilename.lastIndexOf('.');
        if (dot < 0 || dot == originalFilename.length() - 1) return "";
        String ext = originalFilename.substring(dot).toLowerCase();
        return ext.matches("\\.[a-z0-9]{1,10}") ? ext : "";
    }
}
