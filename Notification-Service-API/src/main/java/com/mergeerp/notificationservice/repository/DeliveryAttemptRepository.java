package com.mergeerp.notificationservice.repository;

import com.mergeerp.notificationservice.entity.DeliveryAttempt;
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
 * Repository for DeliveryAttempt entity (audit trail)
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Repository
public interface DeliveryAttemptRepository extends JpaRepository<DeliveryAttempt, UUID> {
    
    /**
     * Find all delivery attempts for a notification
     */
    List<DeliveryAttempt> findByNotificationIdOrderByAttemptNumberAsc(UUID notificationId);
    
    /**
     * Find delivery attempts by notification ID with pagination
     */
    Page<DeliveryAttempt> findByNotificationId(UUID notificationId, Pageable pageable);
    
    /**
     * Find delivery attempts by status
     */
    Page<DeliveryAttempt> findByStatus(String status, Pageable pageable);
    
    /**
     * Find delivery attempts by provider
     */
    Page<DeliveryAttempt> findByProvider(String provider, Pageable pageable);
    
    /**
     * Find failed delivery attempts
     */
    @Query("SELECT d FROM DeliveryAttempt d WHERE d.status = 'FAILED' " +
           "ORDER BY d.attemptedAt DESC")
    Page<DeliveryAttempt> findFailedAttempts(Pageable pageable);
    
    /**
     * Find delivery attempts within date range
     */
    @Query("SELECT d FROM DeliveryAttempt d WHERE " +
           "d.attemptedAt >= :startDate AND d.attemptedAt <= :endDate " +
           "ORDER BY d.attemptedAt DESC")
    Page<DeliveryAttempt> findByDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);
    
    /**
     * Count delivery attempts by status
     */
    long countByStatus(String status);
    
    /**
     * Count delivery attempts by provider
     */
    long countByProvider(String provider);
    
    /**
     * Find latest delivery attempt for a notification
     */
    @Query("SELECT d FROM DeliveryAttempt d WHERE d.notificationId = :notificationId " +
           "ORDER BY d.attemptNumber DESC LIMIT 1")
    DeliveryAttempt findLatestAttemptForNotification(@Param("notificationId") UUID notificationId);
    
    /**
     * Calculate average delivery duration by provider
     */
    @Query("SELECT AVG(d.durationMs) FROM DeliveryAttempt d WHERE " +
           "d.provider = :provider AND d.status = 'SUCCESS'")
    Double calculateAverageDurationByProvider(@Param("provider") String provider);
    
    /**
     * Find old delivery attempts for cleanup (retention policy)
     */
    @Query("SELECT d FROM DeliveryAttempt d WHERE d.attemptedAt < :cutoffDate")
    List<DeliveryAttempt> findOldDeliveryAttempts(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    /**
     * Delete old delivery attempts (for retention policy)
     */
    void deleteByAttemptedAtBefore(LocalDateTime cutoffDate);
}
