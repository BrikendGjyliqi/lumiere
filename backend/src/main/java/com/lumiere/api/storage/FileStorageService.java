package com.lumiere.api.storage;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp");
    private static final String UPLOADS_URL_PREFIX = "/uploads/";

    private final Path uploadDir;

    public FileStorageService(@Value("${lumiere.storage.upload-dir}") String uploadDir) {
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @PostConstruct
    void init() {
        try {
            Files.createDirectories(uploadDir);
        } catch (IOException e) {
            throw new IllegalStateException("Could not create upload directory: " + uploadDir, e);
        }
    }

    public String store(MultipartFile file) {
        String extension = extractExtension(file.getOriginalFilename());
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new UnsupportedFileTypeException("Only jpg, jpeg, png, and webp images are allowed.");
        }

        String filename = UUID.randomUUID() + "." + extension;
        Path target = uploadDir.resolve(filename);

        try (InputStream in = file.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to store uploaded file.", e);
        }

        return UPLOADS_URL_PREFIX + filename;
    }

    public void delete(String relativeUrl) {
        if (relativeUrl == null || !relativeUrl.startsWith(UPLOADS_URL_PREFIX)) {
            return;
        }
        String filename = relativeUrl.substring(UPLOADS_URL_PREFIX.length());
        try {
            Files.deleteIfExists(uploadDir.resolve(filename));
        } catch (IOException e) {
            // Best-effort cleanup; a stray file on disk is not worth failing the request over.
        }
    }

    private String extractExtension(String originalFilename) {
        if (originalFilename == null || !originalFilename.contains(".")) {
            throw new UnsupportedFileTypeException("Uploaded file must have a valid extension.");
        }
        String extension = originalFilename.substring(originalFilename.lastIndexOf('.') + 1).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new UnsupportedFileTypeException("Only jpg, jpeg, png, and webp images are allowed.");
        }
        return extension;
    }
}
