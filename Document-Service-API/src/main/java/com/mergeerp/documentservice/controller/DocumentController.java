package com.mergeerp.documentservice.controller;

import com.mergeerp.documentservice.dto.request.DocumentRequest;
import com.mergeerp.documentservice.dto.response.ApiResponse;
import com.mergeerp.documentservice.dto.response.DocumentResponse;
import com.mergeerp.documentservice.enums.DocumentStatus;
import com.mergeerp.documentservice.enums.DocumentType;
import com.mergeerp.documentservice.service.DocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/documents")
@RequiredArgsConstructor
@Tag(name = "Document Management", description = "APIs for managing documents")
@SecurityRequirement(name = "bearerAuth")
@CrossOrigin(origins = "*")
public class DocumentController {
    
    private final DocumentService documentService;
    
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ROLE_SUPER_ADMIN', 'ROLE_SCHOOL_ADMIN', 'ROLE_TEACHER')")
    @Operation(summary = "Upload document", description = "Upload a new document")
    public ResponseEntity<ApiResponse<DocumentResponse>> uploadDocument(
            @Valid @ModelAttribute DocumentRequest request,
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {
        
        Map<String, Object> principal = (Map<String, Object>) authentication.getPrincipal();
        UUID userId = UUID.fromString(principal.get("userId").toString());
        UUID schoolId = UUID.fromString(principal.get("schoolId").toString());
        
        DocumentResponse response = documentService.uploadDocument(request, file, userId, schoolId);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Document uploaded successfully", response));
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ROLE_SUPER_ADMIN', 'ROLE_SCHOOL_ADMIN', 'ROLE_TEACHER')")
    @Operation(summary = "Update document", description = "Update document metadata")
    public ResponseEntity<ApiResponse<DocumentResponse>> updateDocument(
            @PathVariable UUID id,
            @Valid @RequestBody DocumentRequest request,
            Authentication authentication) {
        
        Map<String, Object> principal = (Map<String, Object>) authentication.getPrincipal();
        UUID userId = UUID.fromString(principal.get("userId").toString());
        
        DocumentResponse response = documentService.updateDocument(id, request, userId);
        
        return ResponseEntity.ok(ApiResponse.success("Document updated successfully", response));
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ROLE_SUPER_ADMIN', 'ROLE_SCHOOL_ADMIN', 'ROLE_TEACHER')")
    @Operation(summary = "Delete document", description = "Soft delete a document")
    public ResponseEntity<ApiResponse<Void>> deleteDocument(
            @PathVariable UUID id,
            Authentication authentication) {
        
        Map<String, Object> principal = (Map<String, Object>) authentication.getPrincipal();
        UUID userId = UUID.fromString(principal.get("userId").toString());
        
        documentService.deleteDocument(id, userId);
        
        return ResponseEntity.ok(ApiResponse.success("Document deleted successfully", null));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get document", description = "Get document by ID")
    public ResponseEntity<ApiResponse<DocumentResponse>> getDocument(@PathVariable UUID id) {
        DocumentResponse response = documentService.getDocumentById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping
    @Operation(summary = "List documents", description = "List documents with filters")
    public ResponseEntity<ApiResponse<Page<DocumentResponse>>> listDocuments(
            @RequestParam(required = false) UUID schoolId,
            @RequestParam(required = false) DocumentType documentType,
            @RequestParam(required = false) DocumentStatus status,
            @RequestParam(required = false) String title,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "uploadedAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<DocumentResponse> response = documentService.listDocuments(
                schoolId, documentType, status, title, pageable);
        
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/download/{id}")
    @Operation(summary = "Download document", description = "Download document file")
    public ResponseEntity<Resource> downloadDocument(
            @PathVariable UUID id,
            Authentication authentication) {
        
        Map<String, Object> principal = (Map<String, Object>) authentication.getPrincipal();
        UUID userId = UUID.fromString(principal.get("userId").toString());
        
        Resource resource = documentService.downloadDocument(id, userId);
        
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }
}
