package com.mergeerp.notificationservice.dto;

import com.mergeerp.notificationservice.enums.NotificationPriority;
import com.mergeerp.notificationservice.enums.NotificationType;
import jakarta.validation.constraints.NotBlank;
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
 * Request DTO for sending a single notification
 * Supports both template-based and direct message sending
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SendNotificationRequest {
    
    /**
     * Recipient user ID (required)
     */
    @NotNull(message = "Recipient ID is required")
    private UUID recipientId;
    
    /**
     * Optional template code for template-based notifications
     * Example: "ASSIGNMENT_CREATED", "EXAM_REMINDER"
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
     * Template variables for template-based notifications
     * Example: {"studentName": "John", "assignmentTitle": "Math Homework"}
     */
    private Map<String, Object> templateVariables;
    
    /**
     * Priority level (default: MEDIUM)
     */
    @Builder.Default
    private NotificationPriority priority = NotificationPriority.MEDIUM;
    
    /**
     * Scheduled delivery time (null for immediate delivery)
     */
    private LocalDateTime scheduledAt;
    
    /**
     * Idempotency key to prevent duplicate sends
     * If not provided, will be auto-generated
     */
    private String idempotencyKey;
    
    /**
     * Additional metadata as key-value pairs
     */
    private Map<String, String> metadata;
    
    /**
     * Correlation ID for distributed tracing
     */
    private String correlationId;
    
    /**
     * Recipient email (optional, will be fetched if not provided)
     */
    private String recipientEmail;
    
    /**
     * Recipient phone (optional, will be fetched if not provided)
     */
    private String recipientPhone;
    
    /**
     * Recipient device token for push (optional, will be fetched if not provided)
     */
    private String recipientDeviceToken;
}
