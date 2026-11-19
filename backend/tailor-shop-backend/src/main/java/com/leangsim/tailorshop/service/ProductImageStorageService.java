package com.leangsim.tailorshop.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;

@Service
public class ProductImageStorageService {

    private static final long MAX_SIZE = 5L * 1024 * 1024;

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp",
            "image/gif"
    );

    // Folder ដែលរក្សាទុករូបភាព
    private final Path uploadRoot = Paths
            .get("uploads", "products")
            .toAbsolutePath()
            .normalize();

    // Upload និង Save រូបភាព
    public String store(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please select an image file."
            );
        }

        // ពិនិត្យទំហំរូបភាព
        if (file.getSize() > MAX_SIZE) {
            throw new IllegalArgumentException(
                    "Image size must not exceed 5 MB."
            );
        }

        // ពិនិត្យប្រភេទ File
        String contentType = file.getContentType();

        if (contentType == null ||
                !ALLOWED_TYPES.contains(contentType.toLowerCase())) {

            throw new IllegalArgumentException(
                    "Only JPG, PNG, WEBP and GIF images are allowed."
            );
        }

        // កំណត់ Extension
        String extension = switch (contentType.toLowerCase()) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            case "image/gif" -> ".gif";
            default -> throw new IllegalArgumentException(
                    "Unsupported image type."
            );
        };

        // បង្កើតឈ្មោះ File ថ្មី
        String filename = UUID.randomUUID() + extension;

        try {

            // បង្កើត Folder ប្រសិនបើមិនទាន់មាន
            Files.createDirectories(uploadRoot);

            Path destination = uploadRoot
                    .resolve(filename)
                    .normalize();

            if (!destination.startsWith(uploadRoot)) {
                throw new IllegalArgumentException(
                        "Invalid image path."
                );
            }

            // Save រូបភាពទៅក្នុង Folder
            file.transferTo(destination);

            // Return URL ទៅរក្សាទុកក្នុង Database
            return "/uploads/products/" + filename;

        } catch (IOException ex) {

            throw new IllegalStateException(
                    "Could not save product image.",
                    ex
            );
        }
    }

    // លុបរូបភាពចាស់
    public void delete(String imageUrl) {

        if (imageUrl == null || imageUrl.isBlank()) {
            return;
        }

        String prefix = "/uploads/products/";

        if (!imageUrl.startsWith(prefix)) {
            return;
        }

        String filename = imageUrl.substring(prefix.length());

        Path target = uploadRoot
                .resolve(filename)
                .normalize();

        if (!target.startsWith(uploadRoot)) {
            return;
        }

        try {

            Files.deleteIfExists(target);

        } catch (IOException ex) {

            throw new IllegalStateException(
                    "Could not delete product image.",
                    ex
            );
        }
    }
}