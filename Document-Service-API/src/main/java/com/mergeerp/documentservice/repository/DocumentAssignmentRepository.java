package com.mergeerp.documentservice.repository;

import com.mergeerp.documentservice.entity.DocumentAssignment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DocumentAssignmentRepository extends JpaRepository<DocumentAssignment, UUID> {
    
    List<DocumentAssignment> findByDocumentId(UUID documentId);
    
    Page<DocumentAssignment> findByTargetClassId(UUID classId, Pageable pageable);
    
    @Query("SELECT da FROM DocumentAssignment da WHERE " +
           "da.targetStudentIds LIKE CONCAT('%', :studentId, '%')")
    List<DocumentAssignment> findAssignedToStudent(@Param("studentId") String studentId);
}
