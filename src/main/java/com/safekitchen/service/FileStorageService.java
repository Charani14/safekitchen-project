package com.safekitchen.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

// Saves uploaded hotel photos to the uploads folder
@Service
public class FileStorageService {

    // Allowed image types and their file extensions
    private static final Map<String, String> EXTENSIONS = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp");

    // Folder for uploads (from application.properties)
    @Value("${app.upload-dir:uploads}")
    private String uploadDir;

    // Save image and return its public URL path; returns null if no file was chosen
    public String storeHotelImage(MultipartFile file) throws IOException {
        // no file chosen: keep old photo
        if (file == null || file.isEmpty()) {
            return null;
        }
        // only jpg, png, webp allowed
        String ext = EXTENSIONS.get(file.getContentType());
        if (ext == null) {
            throw new BusinessException("Only JPG, PNG or WEBP images are allowed");
        }
        // create folder uploads/hotels if missing
        Path dir = Paths.get(uploadDir, "hotels");
        Files.createDirectories(dir);
        // random unique name so files never clash
        String name = UUID.randomUUID() + ext;
        Files.copy(file.getInputStream(), dir.resolve(name), StandardCopyOption.REPLACE_EXISTING);
        return "/uploads/hotels/" + name;
    }
}
