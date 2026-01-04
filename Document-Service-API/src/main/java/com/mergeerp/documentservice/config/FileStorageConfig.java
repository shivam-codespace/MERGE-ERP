package com.mergeerp.documentservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class FileStorageConfig {
    
    @Value("${document.storage.path:./documents}")
    private String storagePath;
    
    @PostConstruct
    public void init() {
        try {
            Path path = Paths.get(storagePath);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
                System.out.println("📁 Created document storage directory: " + path.toAbsolutePath());
            }
        } catch (IOException e) {
            throw new RuntimeException("Could not create document storage directory!", e);
        }
    }
}
