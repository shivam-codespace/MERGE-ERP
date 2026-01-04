package com.mergeerp.studentservice.repository;

import com.mergeerp.studentservice.entity.StudentStatusHistory;
import com.mergeerp.studentservice.enums.StudentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Repository for StudentStatusHistory entity
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Repository
public interface StudentStatusHistoryRepository extends JpaRepository<StudentStatusHistory, UUID> {

    /**
     * Find all status history for a student
     */
    List<StudentStatusHistory> findByStudentIdOrderByChangedAtDesc(UUID studentId);

    /**
     * Find status history for a student with pagination
     */
    Page<StudentStatusHistory> findByStudentId(UUID studentId, Pageable pageable);

    /**
     * Find status history by status
     */
    List<StudentStatusHistory> findByToStatus(StudentStatus toStatus);

    /**
     * Find status history by date range
     */
    List<StudentStatusHistory> findByChangedAtBetween(Instant startDate, Instant endDate);

    /**
     * Find latest status change for a student
     */
    StudentStatusHistory findFirstByStudentIdOrderByChangedAtDesc(UUID studentId);

    /**
     * Count status changes for a student
     */
    long countByStudentId(UUID studentId);

    /**
     * Delete all history for a student
     */
    void deleteByStudentId(UUID studentId);
}
