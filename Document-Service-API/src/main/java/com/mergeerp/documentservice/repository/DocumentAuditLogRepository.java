package com.mergeerp.documentservice.repository;

import com.mergeerp.documentservice.entity.DocumentAuditLog;
import com.mergeerp.documentservice.enums.AuditAction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface DocumentAuditLogRepository extends JpaRepository<DocumentAuditLog, UUID> {
    
    Page<DocumentAuditLog> findByDocumentId(UUID documentId, Pageable pageable);
    
    Page<DocumentAuditLog> findByUserId(UUID userId, Pageable pageable);
    
    Page<DocumentAuditLog> findByAction(AuditAction action, Pageable pageable);
}
