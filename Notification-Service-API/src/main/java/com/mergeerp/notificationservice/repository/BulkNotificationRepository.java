package com.mergeerp.notificationservice.repository;

import com.mergeerp.notificationservice.entity.BulkNotification;
import com.mergeerp.notificationservice.enums.NotificationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Repository for BulkNotification entity
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Repository
public interface BulkNotificationRepository extends JpaRepository<BulkNotification, UUID> {
    
    /**
     * Find bulk notifications by school ID (tenant-scoped)
     */
    Page<BulkNotification> findBySchoolId(UUID schoolId, Pageable pageable);
    
    /**
     * Find bulk notifications by status
     */
    Page<BulkNotification> findByStatus(NotificationStatus status, Pageable pageable);
    
    /**
     * Find bulk notifications by creator
     */
    Page<BulkNotification> findByCreatedBy(UUID createdBy, Pageable pageable);
    
    /**
     * Find bulk notifications by school and status (tenant-scoped)
     */
    Page<BulkNotification> findBySchoolIdAndStatus(
            UUID schoolId, 
            NotificationStatus status, 
            Pageable pageable);
    
    /**
     * Find pending bulk notifications for processing
     */
    @Query("SELECT b FROM BulkNotification b WHERE b.status = 'PENDING' " +
           "ORDER BY b.priority DESC, b.createdAt ASC")
    List<BulkNotification> findPendingBulkNotifications();
    
    /**
     * Find bulk notifications created within date range
     */
    @Query("SELECT b FROM BulkNotification b WHERE " +
           "b.createdAt >= :startDate AND b.createdAt <= :endDate " +
           "ORDER BY b.createdAt DESC")
    Page<BulkNotification> findByDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);
    
    /**
     * Count bulk notifications by status
     */
    long countByStatus(NotificationStatus status);
    
    /**
     * Count bulk notifications by status and school (tenant-scoped)
     */
    long countByStatusAndSchoolId(NotificationStatus status, UUID schoolId);
    
    /**
     * Find incomplete bulk notifications (not fully sent)
     */
    @Query("SELECT b FROM BulkNotification b WHERE " +
           "b.status IN ('PENDING', 'RETRY') AND " +
           "(b.sentCount + b.failedCount) < b.totalRecipients")
    List<BulkNotification> findIncompleteBulkNotifications();
}
