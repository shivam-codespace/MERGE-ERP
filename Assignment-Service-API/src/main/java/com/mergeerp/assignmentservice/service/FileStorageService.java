package com.mergeerp.assignmentservice.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
    
    String storeFile(MultipartFile file, String folder);
    
    Resource loadFileAsResource(String fileName);
    
    void deleteFile(String fileName);
}
