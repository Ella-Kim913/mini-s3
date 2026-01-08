package com.practice.minis3.service;

import com.practice.minis3.model.FileMetadata;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface StorageService {
    String uploadFile(MultipartFile file);
    Resource downloadFile(String key);
    void deleteFile(String key);
    FileMetadata saveFileMetadata(MultipartFile file);
}
