package com.mergeerp.documentservice.controller;

import com.mergeerp.documentservice.dto.response.ApiResponse;
import com.mergeerp.documentservice.dto.response.DocumentAuditLogResponse;
import com.mergeerp.documentservice.service.DocumentAuditService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/documents/audit")
@RequiredArgsConstructor
@Tag(name = "Document Audit", description = "APIs for document audit logs")
@SecurityRequirement(name = "bearerAuth")
@CrossOrigin(origins = "*")
public class DocumentAuditController {
    
    private final DocumentAuditService auditService;
    
    @GetMapping
    @PreAuthorize("hasAnyRole('ROLE_SUPER_ADMIN', 'ROLE_SCHOOL_ADMIN')")
    @Operation(summary = "List audit logs", description = "Get audit logs for a document")
    public ResponseEntity<ApiResponse<Page<DocumentAuditLogResponse>>> listAuditLogs(
            @RequestParam UUID documentId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "actionAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<DocumentAuditLogResponse> response = auditService.listAuditLogs(documentId, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
