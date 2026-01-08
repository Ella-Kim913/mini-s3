package com.practice.minis3.repository;

import com.practice.minis3.model.FileMetadata;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FileRepository extends JpaRepository<FileMetadata, String> {
    // Basic CRUD methods like save(), findById(), and delete() are already included!
}
