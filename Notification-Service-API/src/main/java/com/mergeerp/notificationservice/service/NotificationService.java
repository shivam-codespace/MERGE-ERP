package com.mergeerp.notificationservice.service;

import com.mergeerp.notificationservice.dto.*;
import com.mergeerp.notificationservice.enums.NotificationStatus;
import com.mergeerp.notificationservice.enums.NotificationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Service interface for notification management
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public interface NotificationService {
    
    /**
     * Send a notification (immediate or scheduled)
     * Supports idempotency via idempotencyKey
     * 
     * @param request Send notification request
     * @param senderId User ID sending the notification
     * @param schoolId School ID for tenant scoping
     * @return Notification response
     */
    NotificationResponse send(SendNotificationRequest request, UUID senderId, UUID schoolId);
    
    /**
     * Schedule a notification for future delivery
     * 
     * @param request Schedule notification request
     * @param senderId User ID scheduling the notification
     * @param schoolId School ID for tenant scoping
     * @return Notification response
     */
    NotificationResponse schedule(ScheduleNotificationRequest request, UUID senderId, UUID schoolId);
    
    /**
     * Send bulk notifications to multiple recipients
     * 
     * @param request Bulk send request
     * @param senderId User ID sending the notifications
     * @param schoolId School ID for tenant scoping
     * @return Bulk notification response
     */
    BulkNotificationResponse bulkSend(BulkSendRequest request, UUID senderId, UUID schoolId);
    
    /**
     * Cancel a pending or scheduled notification
     * 
     * @param request Cancel notification request
     * @param userId User ID performing the cancellation
     * @param schoolId School ID for tenant scoping
     */
    void cancel(CancelNotificationRequest request, UUID userId, UUID schoolId);
    
    /**
     * Get notification status
     * 
     * @param id Notification ID
     * @param userId User ID requesting the status
     * @param role User role for access control
     * @param schoolId School ID for tenant scoping
     * @return Notification status response
     */
    NotificationStatusResponse getStatus(UUID id, UUID userId, String role, UUID schoolId);
    
    /**
     * Get notification by ID with access control
     * 
     * @param id Notification ID
     * @param userId User ID requesting the notification
     * @param role User role for access control
     * @param schoolId School ID for tenant scoping
     * @return Notification response
     */
    NotificationResponse getById(UUID id, UUID userId, String role, UUID schoolId);
    
    /**
     * List notifications with filters and role-based access control
     * 
     * @param recipientId Recipient ID filter
     * @param schoolId School ID filter (tenant scoping)
     * @param status Status filter
     * @param type Type filter
     * @param startDate Start date filter
     * @param endDate End date filter
     * @param userId User ID for access control
     * @param role User role for access control
     * @param pageable Pagination parameters
     * @return Page of notification responses
     */
    Page<NotificationResponse> list(
            UUID recipientId,
            UUID schoolId,
            NotificationStatus status,
            NotificationType type,
            LocalDateTime startDate,
            LocalDateTime endDate,
            UUID userId,
            String role,
            Pageable pageable);
    
    /**
     * Retry failed notifications (admin only)
     * 
     * @return Number of notifications retried
     */
    int retryFailed();
    
    /**
     * Retry notifications in Dead Letter Queue (admin only)
     * 
     * @return Number of notifications retried
     */
    int retryDLQ();
}
