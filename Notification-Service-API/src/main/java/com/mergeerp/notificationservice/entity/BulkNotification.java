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
 * Bulk notification entity for sending to multiple recipients
 * Tracks overall progress and individual notification IDs
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Entity
@Table(name = "bulk_notifications", indexes = {
    @Index(name = "idx_bulk_school_id", columnList = "school_id"),
    @Index(name = "idx_bulk_status", columnList = "status"),
    @Index(name = "idx_bulk_created_by", columnList = "created_by"),
    @Index(name = "idx_bulk_created_at", columnList = "created_at")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BulkNotification {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    /**
     * School ID for multi-tenancy
     */
    @Column(name = "school_id")
    private UUID schoolId;
    
    /**
     * Optional template ID
     */
    @Column(name = "template_id")
    private UUID templateId;
    
    /**
     * Recipient IDs as JSON array
     * Example: ["uuid1", "uuid2", "uuid3"]
     */
    @Column(name = "recipient_ids", columnDefinition = "TEXT", nullable = false)
    private String recipientIds;
    
    /**
     * Notification type
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NotificationType type;
    
    /**
     * Notification subject
     */
    @Column(nullable = false, length = 500)
    private String subject;
    
    /**
     * Notification message
     */
    @Column(columnDefinition = "TEXT", nullable = false)
    private String message;
    
    /**
     * Overall bulk notification status
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private NotificationStatus status = NotificationStatus.PENDING;
    
    /**
     * Priority level
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private NotificationPriority priority = NotificationPriority.MEDIUM;
    
    /**
     * Total number of recipients
     */
    @Column(name = "total_recipients", nullable = false)
    private Integer totalRecipients;
    
    /**
     * Number of successfully sent notifications
     */
    @Column(name = "sent_count", nullable = false)
    @Builder.Default
    private Integer sentCount = 0;
    
    /**
     * Number of failed notifications
     */
    @Column(name = "failed_count", nullable = false)
    @Builder.Default
    private Integer failedCount = 0;
    
    /**
     * Number of pending notifications
     */
    @Column(name = "pending_count", nullable = false)
    @Builder.Default
    private Integer pendingCount = 0;
    
    /**
     * Timestamp when bulk send started
     */
    @Column(name = "started_at")
    private LocalDateTime startedAt;
    
    /**
     * Timestamp when bulk send completed
     */
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    
    /**
     * Individual notification IDs as JSON array
     * Example: ["notif-uuid1", "notif-uuid2"]
     */
    @Column(name = "notification_ids", columnDefinition = "TEXT")
    private String notificationIds;
    
    /**
     * Batch size for processing
     */
    @Column(name = "batch_size")
    @Builder.Default
    private Integer batchSize = 50;
    
    /**
     * Additional metadata as JSON
     */
    @Column(columnDefinition = "TEXT")
    private String metadata;
    
    /**
     * Timestamp when bulk notification was created
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * Timestamp when bulk notification was last updated
     */
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    /**
     * User ID who created this bulk notification
     */
    @Column(name = "created_by")
    private UUID createdBy;
    
    /**
     * Correlation ID for distributed tracing
     */
    @Column(name = "correlation_id", length = 100)
    private String correlationId;
}
