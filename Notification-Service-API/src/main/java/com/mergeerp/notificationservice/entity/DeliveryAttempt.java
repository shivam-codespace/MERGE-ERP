package com.mergeerp.notificationservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Audit trail for each notification delivery attempt
 * Provides complete visibility into delivery lifecycle
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Entity
@Table(name = "delivery_attempts", indexes = {
    @Index(name = "idx_delivery_notification_id", columnList = "notification_id"),
    @Index(name = "idx_delivery_status", columnList = "status"),
    @Index(name = "idx_delivery_provider", columnList = "provider"),
    @Index(name = "idx_delivery_attempted_at", columnList = "attempted_at")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeliveryAttempt {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    /**
     * Reference to the notification being delivered
     */
    @Column(name = "notification_id", nullable = false)
    private UUID notificationId;
    
    /**
     * Attempt number (1, 2, 3, etc.)
     */
    @Column(name = "attempt_number", nullable = false)
    private Integer attemptNumber;
    
    /**
     * Provider used for this attempt (e.g., "SMTP", "Twilio", "FCM")
     */
    @Column(nullable = false, length = 50)
    private String provider;
    
    /**
     * Delivery status for this attempt (SUCCESS, FAILED, TIMEOUT)
     */
    @Column(nullable = false, length = 20)
    private String status;
    
    /**
     * HTTP status code or provider-specific status code
     */
    @Column(name = "status_code")
    private Integer statusCode;
    
    /**
     * Error code if delivery failed
     */
    @Column(name = "error_code", length = 100)
    private String errorCode;
    
    /**
     * Error message if delivery failed
     */
    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;
    
    /**
     * Raw provider response (JSON or text)
     */
    @Column(name = "provider_response", columnDefinition = "TEXT")
    private String providerResponse;
    
    /**
     * Provider-specific message ID for tracking
     */
    @Column(name = "provider_message_id", length = 255)
    private String providerMessageId;
    
    /**
     * Time taken for delivery attempt in milliseconds
     */
    @Column(name = "duration_ms")
    private Long durationMs;
    
    /**
     * Timestamp when delivery was attempted
     */
    @CreationTimestamp
    @Column(name = "attempted_at", nullable = false, updatable = false)
    private LocalDateTime attemptedAt;
    
    /**
     * Additional metadata as JSON string
     */
    @Column(columnDefinition = "TEXT")
    private String metadata;
    
    /**
     * Correlation ID for distributed tracing
     */
    @Column(name = "correlation_id", length = 100)
    private String correlationId;
}
