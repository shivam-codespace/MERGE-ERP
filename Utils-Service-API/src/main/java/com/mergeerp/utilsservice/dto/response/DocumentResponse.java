package com.mergeerp.utilsservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentResponse {
    private UUID documentId;
    private String documentType;
    private String fileName;
    private String downloadUrl;
    private String fileFormat;
    private Long fileSize;
    private LocalDateTime generatedAt;
    private LocalDateTime expiresAt;
    private List<DocumentResponse> bulkDocuments; // For bulk generation
}
