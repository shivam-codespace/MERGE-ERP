package com.mergeerp.documentservice.repository;

import com.mergeerp.documentservice.entity.Document;
import com.mergeerp.documentservice.enums.DocumentStatus;
import com.mergeerp.documentservice.enums.DocumentType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface DocumentRepository extends JpaRepository<Document, UUID> {
    
    Page<Document> findBySchoolId(UUID schoolId, Pageable pageable);
    
    Page<Document> findBySchoolIdAndStatus(UUID schoolId, DocumentStatus status, Pageable pageable);
    
    Page<Document> findByUploadedById(UUID uploadedById, Pageable pageable);
    
    Page<Document> findByDocumentType(DocumentType type, Pageable pageable);
    
    @Query("SELECT d FROM Document d WHERE " +
           "(:schoolId IS NULL OR d.schoolId = :schoolId) AND " +
           "(:documentType IS NULL OR d.documentType = :documentType) AND " +
           "(:status IS NULL OR d.status = :status) AND " +
           "(:title IS NULL OR LOWER(d.title) LIKE LOWER(CONCAT('%', :title, '%')))")
    Page<Document> searchDocuments(
        @Param("schoolId") UUID schoolId,
        @Param("documentType") DocumentType documentType,
        @Param("status") DocumentStatus status,
        @Param("title") String title,
        Pageable pageable
    );
}
