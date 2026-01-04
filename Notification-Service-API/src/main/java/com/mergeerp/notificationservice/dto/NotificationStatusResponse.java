package com.mergeerp.notificationservice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for notification status check
 * Lightweight response for status queries
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class NotificationStatusResponse {
    
    private UUID id;
    
    private String status;
    
    private String type;
    
    private Integer retryCount;
    
    private LocalDateTime sentAt;
    
    private LocalDateTime nextRetryAt;
    
    private String errorMessage;
    
    private String provider;
    
    private String providerMessageId;
    
    private LocalDateTime createdAt;
    
    private String correlationId;
}
