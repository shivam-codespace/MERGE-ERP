package com.mergeerp.documentservice.service;

import com.mergeerp.documentservice.dto.response.DocumentAuditLogResponse;
import com.mergeerp.documentservice.entity.DocumentAuditLog;
import com.mergeerp.documentservice.enums.AuditAction;
import com.mergeerp.documentservice.repository.DocumentAuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class DocumentAuditServiceImpl implements DocumentAuditService {
    
    private final DocumentAuditLogRepository auditLogRepository;
    
    @Override
    public void logAction(UUID documentId, UUID userId, AuditAction action) {
        log.info("Logging audit action: {} for document: {} by user: {}", action, documentId, userId);
        
        DocumentAuditLog auditLog = DocumentAuditLog.builder()
                .documentId(documentId)
                .userId(userId)
                .action(action)
                .actionAt(LocalDateTime.now())
                .build();
        
        auditLogRepository.save(auditLog);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<DocumentAuditLogResponse> listAuditLogs(UUID documentId, Pageable pageable) {
        log.info("Listing audit logs for document: {}", documentId);
        
        Page<DocumentAuditLog> logs = auditLogRepository.findByDocumentId(documentId, pageable);
        return logs.map(this::mapToResponse);
    }
    
    private DocumentAuditLogResponse mapToResponse(DocumentAuditLog log) {
        return DocumentAuditLogResponse.builder()
                .id(log.getId())
                .documentId(log.getDocumentId())
                .userId(log.getUserId())
                .action(log.getAction().name())
                .actionAt(log.getActionAt())
                .build();
    }
}
