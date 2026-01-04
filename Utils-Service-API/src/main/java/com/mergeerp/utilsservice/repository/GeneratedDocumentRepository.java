package com.mergeerp.utilsservice.repository;

import com.mergeerp.utilsservice.entity.GeneratedDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface GeneratedDocumentRepository extends JpaRepository<GeneratedDocument, UUID> {
    
    List<GeneratedDocument> findBySchoolIdAndDocumentType(UUID schoolId, String documentType);
    
    List<GeneratedDocument> findByStudentIdAndDocumentType(UUID studentId, String documentType);
    
    Optional<GeneratedDocument> findByStudentIdAndExamIdAndDocumentType(
        UUID studentId, UUID examId, String documentType
    );
    
    List<GeneratedDocument> findByExpiresAtBeforeAndStatus(LocalDateTime expiresAt, String status);
    
    List<GeneratedDocument> findBySchoolIdAndClassIdAndDocumentType(
        UUID schoolId, UUID classId, String documentType
    );
}
