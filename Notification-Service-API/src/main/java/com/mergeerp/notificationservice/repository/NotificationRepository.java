package com.mergeerp.notificationservice.repository;

import com.mergeerp.notificationservice.entity.Notification;
import com.mergeerp.notificationservice.enums.NotificationStatus;
import com.mergeerp.notificationservice.enums.NotificationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Notification entity with idempotency and retry support
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {
    
    /**
     * Find notification by idempotency key (for duplicate prevention)
     */
    Optional<Notification> findByIdempotencyKey(String idempotencyKey);
    
    /**
     * Find notifications by recipient ID with pagination
     */
    Page<Notification> findByRecipientId(UUID recipientId, Pageable pageable);
    
    /**
     * Find notifications by school ID with pagination (tenant scoping)
     */
    Page<Notification> findBySchoolId(UUID schoolId, Pageable pageable);
    
    /**
     * Find notifications by status with pagination
     */
    Page<Notification> findByStatus(NotificationStatus status, Pageable pageable);
    
    /**
     * Find notifications by type with pagination
     */
    Page<Notification> findByType(NotificationType type, Pageable pageable);
    
    /**
     * Find notifications ready for retry (status=FAILED and retryCount < maxRetries)
     */
    @Query("SELECT n FROM Notification n WHERE n.status = :status AND n.retryCount < :maxRetries")
    List<Notification> findByStatusAndRetryCountLessThan(
            @Param("status") NotificationStatus status, 
            @Param("maxRetries") Integer maxRetries);
    
    /**
     * Find scheduled notifications ready for delivery (scheduledAt <= now and status=SCHEDULED)
     */
    @Query("SELECT n FROM Notification n WHERE n.status = 'SCHEDULED' AND n.scheduledAt <= :now")
    List<Notification> findScheduledNotificationsReadyForDelivery(@Param("now") LocalDateTime now);
    
    /**
     * Find notifications ready for retry based on nextRetryAt
     */
    @Query("SELECT n FROM Notification n WHERE n.status IN ('FAILED', 'RETRY') " +
           "AND n.nextRetryAt IS NOT NULL AND n.nextRetryAt <= :now " +
           "AND n.retryCount < :maxRetries")
    List<Notification> findNotificationsReadyForRetry(
            @Param("now") LocalDateTime now, 
            @Param("maxRetries") Integer maxRetries);
    
    /**
     * Advanced search with multiple filters
     */
    @Query("SELECT n FROM Notification n WHERE " +
           "(:recipientId IS NULL OR n.recipientId = :recipientId) AND " +
           "(:schoolId IS NULL OR n.schoolId = :schoolId) AND " +
           "(:status IS NULL OR n.status = :status) AND " +
           "(:type IS NULL OR n.type = :type) AND " +
           "(:startDate IS NULL OR n.createdAt >= :startDate) AND " +
           "(:endDate IS NULL OR n.createdAt <= :endDate)")
    Page<Notification> searchNotifications(
            @Param("recipientId") UUID recipientId,
            @Param("schoolId") UUID schoolId,
            @Param("status") NotificationStatus status,
            @Param("type") NotificationType type,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);
    
    /**
     * Count notifications by status for metrics
     */
    long countByStatus(NotificationStatus status);
    
    /**
     * Count notifications by status and school ID (tenant-scoped metrics)
     */
    long countByStatusAndSchoolId(NotificationStatus status, UUID schoolId);
    
    /**
     * Find notifications by recipient and status
     */
    Page<Notification> findByRecipientIdAndStatus(
            UUID recipientId, 
            NotificationStatus status, 
            Pageable pageable);
    
    /**
     * Find notifications by school and status (tenant-scoped)
     */
    Page<Notification> findBySchoolIdAndStatus(
            UUID schoolId, 
            NotificationStatus status, 
            Pageable pageable);
    
    /**
     * Find old notifications for cleanup (older than retention period)
     */
    @Query("SELECT n FROM Notification n WHERE n.createdAt < :cutoffDate")
    List<Notification> findOldNotifications(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    /**
     * Delete old notifications (for retention policy)
     */
    void deleteByCreatedAtBefore(LocalDateTime cutoffDate);
}
