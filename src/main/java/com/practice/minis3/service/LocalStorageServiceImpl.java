package com.practice.minis3.service;

import com.practice.minis3.exception.FileStorageException;
import com.practice.minis3.model.FileMetadata;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.*;
import java.util.UUID;
import java.time.LocalDateTime;

@Service
@Profile("local")
public class LocalStorageServiceImpl implements StorageService {

    private final Path rootLocation = Paths.get("uploads");

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(rootLocation);
        } catch (IOException e) {
            throw new FileStorageException("Could not initialize storage folder", e);
        }
    }

    @Override
    public FileMetadata saveFileMetadata(MultipartFile file) {
        String path = uploadFile(file);

        FileMetadata metadata = new FileMetadata();
        metadata.setFilename(file.getOriginalFilename());
        metadata.setContentType(file.getContentType());
        metadata.setFileSize(file.getSize());
        metadata.setUploadTimestamp(LocalDateTime.now());
        metadata.setFilePath(path);

        return metadata;
    }

    @Override
    public String uploadFile(MultipartFile file) {
        String uniqueFileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
        Path destinationFile = this.rootLocation.resolve(uniqueFileName).normalize().toAbsolutePath();

        try {
            Files.copy(file.getInputStream(), destinationFile, StandardCopyOption.REPLACE_EXISTING);
            return destinationFile.toString();
        } catch (IOException e) {
            throw new FileStorageException("Could not upload file: " + uniqueFileName, e);
        }
    }

    @Override
    public void deleteFile(String filePath) {
        try {
            Path path = Paths.get(filePath);
            Files.deleteIfExists(path);
        } catch (IOException e) {
            throw new FileStorageException("Could not delete file at path: " + filePath, e);
        }
    }

    @Override
    public Resource downloadFile(String filePath) {
        try {
            Path path = Paths.get(filePath);
            Resource resource = new UrlResource(path.toUri());
            if (resource.exists() || resource.isReadable()) {
                return resource;
            } else {
                throw new FileStorageException("File not found or not readable on disk: " + filePath);
            }
        } catch (MalformedURLException e) {
            throw new FileStorageException("Malformed URL for path: " + filePath, e);
        }
    }
}