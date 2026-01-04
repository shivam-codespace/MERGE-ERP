package com.mergeerp.documentservice.service;

import com.mergeerp.documentservice.dto.response.DocumentAuditLogResponse;
import com.mergeerp.documentservice.enums.AuditAction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface DocumentAuditService {
    
    void logAction(UUID documentId, UUID userId, AuditAction action);
    
    Page<DocumentAuditLogResponse> listAuditLogs(UUID documentId, Pageable pageable);
}
