package com.se.hub.application.common.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    @Value("${file.upload-dir:uploads/documents}")
    private String uploadDir;

    /**
     * Upload file and return the file path
     */
    public String storeFile(MultipartFile file) throws IOException {
        // Validate file
        if (file.isEmpty()) {
            throw new IOException("Failed to store empty file");
        }

        // Get original filename and extension
        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
        String fileExtension = getFileExtension(originalFilename);

        // Validate file type
        if (!isValidFileType(fileExtension)) {
            throw new IOException("Invalid file type. Only PDF, DOCX, TXT, PPTX are allowed");
        }

        // Generate unique filename
        String newFilename = UUID.randomUUID().toString() + "." + fileExtension;

        // Create upload directory if not exists
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Copy file to upload directory
        Path filePath = uploadPath.resolve(newFilename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // Return relative path
        return uploadDir + "/" + newFilename;
    }

    /**
     * Delete file from storage
     */
    public void deleteFile(String filePath) throws IOException {
        if (filePath == null || filePath.isEmpty()) {
            return;
        }

        Path path = Paths.get(filePath);
        if (Files.exists(path)) {
            Files.delete(path);
        }
    }

    /**
     * Get file extension
     */
    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
    }

    /**
     * Validate file type
     */
    private boolean isValidFileType(String extension) {
        return extension.equals("pdf") || 
               extension.equals("docx") || 
               extension.equals("txt") ||
               extension.equals("pptx") ||
               extension.equals("doc");
    }

    /**
     * Get file size from MultipartFile
     */
    public long getFileSize(MultipartFile file) {
        return file.getSize();
    }
}
