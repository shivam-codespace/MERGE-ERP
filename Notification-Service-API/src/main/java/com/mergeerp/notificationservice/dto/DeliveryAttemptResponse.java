package com.mergeerp.notificationservice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for delivery attempt details
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DeliveryAttemptResponse {
    
    private UUID id;
    
    private UUID notificationId;
    
    private Integer attemptNumber;
    
    private String provider;
    
    private String status;
    
    private Integer statusCode;
    
    private String errorCode;
    
    private String errorMessage;
    
    private String providerMessageId;
    
    private Long durationMs;
    
    private LocalDateTime attemptedAt;
}
