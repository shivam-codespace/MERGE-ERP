package com.mergeerp.notificationservice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for notification details
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class NotificationResponse {
    
    private UUID id;
    
    private UUID schoolId;
    
    private UUID recipientId;
    
    private UUID templateId;
    
    private String type;
    
    private String subject;
    
    private String message;
    
    private String status;
    
    private String priority;
    
    private LocalDateTime sentAt;
    
    private Integer retryCount;
    
    private LocalDateTime nextRetryAt;
    
    private String errorMessage;
    
    private String idempotencyKey;
    
    private String provider;
    
    private String providerMessageId;
    
    private LocalDateTime scheduledAt;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    private UUID createdBy;
    
    private String correlationId;
    
    /**
     * Delivery attempts (optional, included when requested)
     */
    private List<DeliveryAttemptResponse> deliveryAttempts;
}
