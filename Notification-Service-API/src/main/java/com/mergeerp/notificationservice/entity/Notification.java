package com.mergeerp.notificationservice.entity;

import com.mergeerp.notificationservice.enums.NotificationPriority;
import com.mergeerp.notificationservice.enums.NotificationStatus;
import com.mergeerp.notificationservice.enums.NotificationType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Core notification entity with idempotency support and retry tracking
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Entity
@Table(name = "notifications", indexes = {
    @Index(name = "idx_notification_recipient_id", columnList = "recipient_id"),
    @Index(name = "idx_notification_school_id", columnList = "school_id"),
    @Index(name = "idx_notification_status", columnList = "status"),
    @Index(name = "idx_notification_type", columnList = "type"),
    @Index(name = "idx_notification_next_retry_at", columnList = "next_retry_at"),
    @Index(name = "idx_notification_idempotency_key", columnList = "idempotency_key"),
    @Index(name = "idx_notification_created_at", columnList = "created_at"),
    @Index(name = "idx_notification_priority", columnList = "priority")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    /**
     * Tenant/School ID for multi-tenancy support
     */
    @Column(name = "school_id")
    private UUID schoolId;
    
    /**
     * Target user ID who will receive the notification
     */
    @Column(name = "recipient_id", nullable = false)
    private UUID recipientId;
    
    /**
     * Optional template ID if using template-based notification
     */
    @Column(name = "template_id")
    private UUID templateId;
    
    /**
     * Notification channel (EMAIL, SMS, PUSH, etc.)
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NotificationType type;
    
    /**
     * Notification subject/title
     */
    @Column(nullable = false, length = 500)
    private String subject;
    
    /**
     * Notification message body (can be HTML for email)
     */
    @Column(columnDefinition = "TEXT", nullable = false)
    private String message;
    
    /**
     * Current delivery status
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private NotificationStatus status = NotificationStatus.PENDING;
    
    /**
     * Priority level for queue processing
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private NotificationPriority priority = NotificationPriority.MEDIUM;
    
    /**
     * Timestamp when notification was successfully sent
     */
    @Column(name = "sent_at")
    private LocalDateTime sentAt;
    
    /**
     * Number of delivery attempts made
     */
    @Column(name = "retry_count", nullable = false)
    @Builder.Default
    private Integer retryCount = 0;
    
    /**
     * Next scheduled retry timestamp (for exponential backoff)
     */
    @Column(name = "next_retry_at")
    private LocalDateTime nextRetryAt;
    
    /**
     * Last error message if delivery failed
     */
    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;
    
    /**
     * Idempotency key to prevent duplicate sends
     * Format: {tenantId}:{recipientId}:{templateId}:{timestamp}
     */
    @Column(name = "idempotency_key", unique = true, length = 255)
    private String idempotencyKey;
    
    /**
     * Additional metadata as JSON string
     */
    @Column(columnDefinition = "TEXT")
    private String metadata;
    
    /**
     * Scheduled delivery time (null for immediate delivery)
     */
    @Column(name = "scheduled_at")
    private LocalDateTime scheduledAt;
    
    /**
     * Provider used for delivery (e.g., "SMTP", "Twilio", "FCM")
     */
    @Column(length = 50)
    private String provider;
    
    /**
     * Provider-specific message ID for tracking
     */
    @Column(name = "provider_message_id", length = 255)
    private String providerMessageId;
    
    /**
     * Recipient email address (cached for email notifications)
     */
    @Column(length = 255)
    private String recipientEmail;
    
    /**
     * Recipient phone number (cached for SMS notifications)
     */
    @Column(name = "recipient_phone", length = 20)
    private String recipientPhone;
    
    /**
     * Recipient device token (cached for push notifications)
     */
    @Column(name = "recipient_device_token", length = 500)
    private String recipientDeviceToken;
    
    /**
     * Timestamp when notification was created
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * Timestamp when notification was last updated
     */
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    /**
     * User ID who created/triggered this notification
     */
    @Column(name = "created_by")
    private UUID createdBy;
    
    /**
     * Correlation ID for distributed tracing
     */
    @Column(name = "correlation_id", length = 100)
    private String correlationId;
}
