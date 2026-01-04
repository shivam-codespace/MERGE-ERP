package com.mergeerp.assignmentservice.repository;

import com.mergeerp.assignmentservice.entity.Assignment;
import com.mergeerp.assignmentservice.enums.AssignmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface AssignmentRepository extends JpaRepository<Assignment, UUID> {
    
    Page<Assignment> findByClassId(UUID classId, Pageable pageable);
    
    Page<Assignment> findByCreatedByTeacherId(UUID teacherId, Pageable pageable);
    
    Page<Assignment> findByStatus(AssignmentStatus status, Pageable pageable);
    
    Page<Assignment> findBySchoolId(UUID schoolId, Pageable pageable);
    
    @Query("SELECT a FROM Assignment a WHERE " +
           "(:title IS NULL OR LOWER(a.title) LIKE LOWER(CONCAT('%', :title, '%'))) AND " +
           "(:classId IS NULL OR a.classId = :classId) AND " +
           "(:status IS NULL OR a.status = :status)")
    Page<Assignment> searchAssignments(
        @Param("title") String title,
        @Param("classId") UUID classId,
        @Param("status") AssignmentStatus status,
        Pageable pageable
    );
}
