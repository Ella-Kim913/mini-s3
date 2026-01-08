package com.practice.minis3.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data // Generates getters, setters, toString, equals, and hashCode methods
public class FileMetadata {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    private String filename;
    private String contentType;
    private long fileSize;
    private LocalDateTime uploadTimestamp;
    private String filePath; // Store the absolute path to the file here
}
