package com.mergeerp.notificationservice.dto;

import com.mergeerp.notificationservice.enums.NotificationPriority;
import com.mergeerp.notificationservice.enums.NotificationType;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Request DTO for sending bulk notifications to multiple recipients
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BulkSendRequest {
    
    /**
     * List of recipient user IDs (required, non-empty)
     */
    @NotEmpty(message = "Recipient IDs are required")
    private List<UUID> recipientIds;
    
    /**
     * Optional template code for template-based notifications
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
     * Same variables will be used for all recipients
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
     * Batch size for processing (default: 50)
     */
    @Builder.Default
    private Integer batchSize = 50;
    
    /**
     * Additional metadata
     */
    private Map<String, String> metadata;
    
    /**
     * Correlation ID for distributed tracing
     */
    private String correlationId;
}
