package com.mergeerp.documentservice.service;

import com.mergeerp.documentservice.dto.request.DocumentRequest;
import com.mergeerp.documentservice.dto.response.DocumentResponse;
import com.mergeerp.documentservice.entity.Document;
import com.mergeerp.documentservice.enums.DocumentStatus;
import com.mergeerp.documentservice.enums.DocumentType;
import com.mergeerp.documentservice.exception.DocumentNotFoundException;
import com.mergeerp.documentservice.exception.UnauthorizedAccessException;
import com.mergeerp.documentservice.repository.DocumentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class DocumentServiceImpl implements DocumentService {
    
    private final DocumentRepository documentRepository;
    private final FileStorageService fileStorageService;
    private final DocumentAuditService auditService;
    
    @Override
    public DocumentResponse uploadDocument(DocumentRequest request, MultipartFile file, UUID userId, UUID schoolId) {
        log.info("Uploading document: {} by user: {}", request.getTitle(), userId);
        
        // Validate file
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be empty");
        }
        
        String fileName = fileStorageService.storeFile(file);
        
        Document document = Document.builder()
                .schoolId(schoolId)
                .uploadedById(userId)
                .title(request.getTitle())
                .description(request.getDescription())
                .documentType(request.getDocumentType())
                .fileUrl(fileName)
                .fileName(file.getOriginalFilename())
                .fileType(file.getContentType())
                .fileSize(file.getSize())
                .status(DocumentStatus.ACTIVE)
                .uploadedAt(LocalDateTime.now())
                .build();
        
        Document saved = documentRepository.save(document);
        log.info("Document uploaded successfully with ID: {}", saved.getId());
        
        // Log audit action
        auditService.logAction(saved.getId(), userId, com.mergeerp.documentservice.enums.AuditAction.UPLOAD);
        
        return mapToResponse(saved);
    }
    
    @Override
    public DocumentResponse updateDocument(UUID id, DocumentRequest request, UUID userId) {
        log.info("Updating document: {} by user: {}", id, userId);
        
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new DocumentNotFoundException("Document not found with ID: " + id));
        
        if (!document.getUploadedById().equals(userId)) {
            throw new UnauthorizedAccessException("You are not authorized to update this document");
        }
        
        if (request.getTitle() != null) {
            document.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            document.setDescription(request.getDescription());
        }
        if (request.getDocumentType() != null) {
            document.setDocumentType(request.getDocumentType());
        }
        document.setUpdatedAt(LocalDateTime.now());
        
        Document updated = documentRepository.save(document);
        log.info("Document updated successfully: {}", id);
        
        // Log audit action
        auditService.logAction(id, userId, com.mergeerp.documentservice.enums.AuditAction.UPDATE);
        
        return mapToResponse(updated);
    }
    
    @Override
    public void deleteDocument(UUID id, UUID userId) {
        log.info("Deleting document: {} by user: {}", id, userId);
        
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new DocumentNotFoundException("Document not found with ID: " + id));
        
        if (!document.getUploadedById().equals(userId)) {
            throw new UnauthorizedAccessException("You are not authorized to delete this document");
        }
        
        // Soft delete
        document.setStatus(DocumentStatus.INACTIVE);
        document.setUpdatedAt(LocalDateTime.now());
        documentRepository.save(document);
        
        // Log audit action
        auditService.logAction(id, userId, com.mergeerp.documentservice.enums.AuditAction.DELETE);
        
        log.info("Document deleted successfully: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentResponse getDocumentById(UUID id) {
        log.info("Fetching document: {}", id);
        
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new DocumentNotFoundException("Document not found with ID: " + id));
        
        return mapToResponse(document);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<DocumentResponse> listDocuments(UUID schoolId, DocumentType documentType,
                                                 DocumentStatus status, String title, Pageable pageable) {
        log.info("Listing documents with filters");
        
        Page<Document> documents = documentRepository.searchDocuments(
                schoolId, documentType, status, title, pageable);
        
        return documents.map(this::mapToResponse);
    }
    
    @Override
    public Resource downloadDocument(UUID id, UUID userId) {
        log.info("Downloading document: {} by user: {}", id, userId);
        
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new DocumentNotFoundException("Document not found with ID: " + id));
        
        // Check if document is active
        if (document.getStatus() == DocumentStatus.INACTIVE) {
            throw new DocumentNotFoundException("Document has been deleted");
        }
        
        // Log audit action
        auditService.logAction(id, userId, com.mergeerp.documentservice.enums.AuditAction.DOWNLOAD);
        
        return fileStorageService.loadFileAsResource(document.getFileUrl());
    }
    
    private DocumentResponse mapToResponse(Document document) {
        return DocumentResponse.builder()
                .id(document.getId())
                .schoolId(document.getSchoolId())
                .uploadedById(document.getUploadedById())
                .title(document.getTitle())
                .description(document.getDescription())
                .documentType(document.getDocumentType().name())
                .fileUrl(document.getFileUrl())
                .fileName(document.getFileName())
                .fileType(document.getFileType())
                .fileSize(document.getFileSize())
                .status(document.getStatus().name())
                .uploadedAt(document.getUploadedAt())
                .updatedAt(document.getUpdatedAt())
                .build();
    }
}
