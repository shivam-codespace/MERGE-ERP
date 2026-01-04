package com.mergeerp.documentservice.service;

import com.mergeerp.documentservice.dto.request.DocumentRequest;
import com.mergeerp.documentservice.dto.response.DocumentResponse;
import com.mergeerp.documentservice.enums.DocumentStatus;
import com.mergeerp.documentservice.enums.DocumentType;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

public interface DocumentService {
    
    DocumentResponse uploadDocument(DocumentRequest request, MultipartFile file, UUID userId, UUID schoolId);
    
    DocumentResponse updateDocument(UUID id, DocumentRequest request, UUID userId);
    
    void deleteDocument(UUID id, UUID userId);
    
    DocumentResponse getDocumentById(UUID id);
    
    Page<DocumentResponse> listDocuments(UUID schoolId, DocumentType documentType, 
                                         DocumentStatus status, String title, Pageable pageable);
    
    Resource downloadDocument(UUID id, UUID userId);
}
