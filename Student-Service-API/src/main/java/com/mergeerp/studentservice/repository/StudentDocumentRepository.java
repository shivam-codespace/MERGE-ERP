package com.mergeerp.studentservice.repository;

import com.mergeerp.studentservice.entity.StudentDocument;
import com.mergeerp.studentservice.enums.DocumentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for StudentDocument entity
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Repository
public interface StudentDocumentRepository extends JpaRepository<StudentDocument, UUID> {

    /**
     * Find all documents for a student
     */
    List<StudentDocument> findByStudentId(UUID studentId);

    /**
     * Find documents by student and type
     */
    List<StudentDocument> findByStudentIdAndDocumentType(UUID studentId, DocumentType documentType);

    /**
     * Find document by student and document name
     */
    Optional<StudentDocument> findByStudentIdAndDocumentName(UUID studentId, String documentName);

    /**
     * Check if document exists for student and type
     */
    boolean existsByStudentIdAndDocumentType(UUID studentId, DocumentType documentType);

    /**
     * Count documents for a student
     */
    long countByStudentId(UUID studentId);

    /**
     * Delete all documents for a student
     */
    void deleteByStudentId(UUID studentId);
}
