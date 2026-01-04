package com.mergeerp.teacherservice.repository;

import com.mergeerp.teacherservice.entity.TeacherStatusHistory;
import com.mergeerp.teacherservice.enums.TeacherStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Repository for TeacherStatusHistory entity
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Repository
public interface TeacherStatusHistoryRepository extends JpaRepository<TeacherStatusHistory, UUID> {

    /**
     * Find all status history for a teacher
     */
    List<TeacherStatusHistory> findByTeacherIdOrderByChangedAtDesc(UUID teacherId);

    /**
     * Find status history for a teacher with pagination
     */
    Page<TeacherStatusHistory> findByTeacherId(UUID teacherId, Pageable pageable);

    /**
     * Find status history by status
     */
    List<TeacherStatusHistory> findByToStatus(TeacherStatus toStatus);

    /**
     * Find status history by date range
     */
    List<TeacherStatusHistory> findByChangedAtBetween(Instant startDate, Instant endDate);

    /**
     * Find latest status change for a teacher
     */
    TeacherStatusHistory findFirstByTeacherIdOrderByChangedAtDesc(UUID teacherId);

    /**
     * Count status changes for a teacher
     */
    long countByTeacherId(UUID teacherId);

    /**
     * Delete all history for a teacher
     */
    void deleteByTeacherId(UUID teacherId);
}
