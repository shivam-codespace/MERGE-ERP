package com.mergeerp.assignmentservice.repository;

import com.mergeerp.assignmentservice.entity.AssignmentSubmission;
import com.mergeerp.assignmentservice.enums.SubmissionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AssignmentSubmissionRepository extends JpaRepository<AssignmentSubmission, UUID> {
    
    Page<AssignmentSubmission> findByAssignmentId(UUID assignmentId, Pageable pageable);
    
    Page<AssignmentSubmission> findByStudentId(UUID studentId, Pageable pageable);
    
    Optional<AssignmentSubmission> findByAssignmentIdAndStudentId(UUID assignmentId, UUID studentId);
    
    List<AssignmentSubmission> findByStudentIdAndStatus(UUID studentId, SubmissionStatus status);
    
    @Query("SELECT COUNT(s) FROM AssignmentSubmission s WHERE s.assignmentId = :assignmentId AND s.status = :status")
    Long countByAssignmentIdAndStatus(
        @Param("assignmentId") UUID assignmentId, 
        @Param("status") SubmissionStatus status
    );
}
