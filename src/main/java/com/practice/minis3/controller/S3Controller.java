package com.practice.minis3.controller;
import com.practice.minis3.model.FileMetadata;
import com.practice.minis3.repository.FileRepository;

import com.practice.minis3.service.StorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/*

Create	POST	/api/files/upload	Accept MultipartFile, return the File ID.
Read    GET    /api/files	Return a list of all file metadata.
Read	GET	/api/files/{id}	Stream the file back to the user.
Update	PUT	/api/files/{id}	Replace an existing file while keeping the ID.
Delete	DELETE	/api/files/{id}	Remove both metadata and the physical file.

 */

@RestController
@RequestMapping("/api/files")
public class S3Controller {
    @Autowired
    private FileRepository fileRepository;
    @Autowired
    private StorageService fileService;

    @PostMapping("/upload")
    public ResponseEntity<FileMetadata> uploadFile(@RequestParam("file") MultipartFile file) {
        FileMetadata metadata = fileService.saveFileMetadata(file);
        FileMetadata saved = fileRepository.save(metadata);

        return ResponseEntity.ok(saved);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Resource> getFile(@PathVariable String id) {
        FileMetadata metadata = fileRepository.findById(id).orElseThrow(() -> new RuntimeException("File with ID " + id + " not found."));
        Resource resource = fileService.downloadFile(metadata.getFilePath());

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(metadata.getContentType()))
                // "inline" opens it in the browser, "attachment" forces a download
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + metadata.getFilename() + "\"")
                .body(resource);
    }

    @GetMapping("")
    public ResponseEntity<List<FileMetadata>> getAllFiles() {
        List<FileMetadata> allMetadata = fileRepository.findAll();

        return ResponseEntity.ok(allMetadata);
    }

    @PutMapping("/{id}")
    public ResponseEntity<FileMetadata> updateFile(@PathVariable String id, @RequestParam("file") MultipartFile file){
        FileMetadata existingMetadata = fileRepository.findById(id).orElseThrow(() -> new RuntimeException("File with ID " + id + " not found."));
        fileService.deleteFile(existingMetadata.getFilePath());

        FileMetadata newMetadata = fileService.saveFileMetadata(file);
        newMetadata.setId(id);

        return ResponseEntity.ok(fileRepository.save(newMetadata));

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteFile(@PathVariable String id){
        FileMetadata metadata = fileRepository.findById(id).orElseThrow(() -> new RuntimeException("File with ID " + id + " not found."));

        fileService.deleteFile(metadata.getFilePath());
        fileRepository.deleteById(id);

        return ResponseEntity.ok("File metadata with ID " + id + " deleted.");

    }

}
