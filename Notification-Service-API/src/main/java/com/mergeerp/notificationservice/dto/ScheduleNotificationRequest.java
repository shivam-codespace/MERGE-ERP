package com.mergeerp.notificationservice.dto;

import com.mergeerp.notificationservice.enums.NotificationPriority;
import com.mergeerp.notificationservice.enums.NotificationType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * Request DTO for scheduling a notification for future delivery
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScheduleNotificationRequest {
    
    /**
     * Recipient user ID (required)
     */
    @NotNull(message = "Recipient ID is required")
    private UUID recipientId;
    
    /**
     * Scheduled delivery time (required, must be in future)
     */
    @NotNull(message = "Scheduled time is required")
    @Future(message = "Scheduled time must be in the future")
    private LocalDateTime scheduledAt;
    
    /**
     * Optional template code
     */
    private String templateCode;
    
    /**
     * Notification type/channel (required)
     */
    @NotNull(message = "Notification type is required")
    private NotificationType type;
    
    /**
     * Subject/title (required if not using template)
     */
    @Size(max = 500, message = "Subject must not exceed 500 characters")
    private String subject;
    
    /**
     * Message body (required if not using template)
     */
    private String message;
    
    /**
     * Template variables
     */
    private Map<String, Object> templateVariables;
    
    /**
     * Priority level (default: MEDIUM)
     */
    @Builder.Default
    private NotificationPriority priority = NotificationPriority.MEDIUM;
    
    /**
     * Idempotency key
     */
    private String idempotencyKey;
    
    /**
     * Additional metadata
     */
    private Map<String, String> metadata;
    
    /**
     * Correlation ID
     */
    private String correlationId;
}
