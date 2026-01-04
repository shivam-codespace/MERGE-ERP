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
 * Response DTO for bulk notification details
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BulkNotificationResponse {
    
    private UUID id;
    
    private UUID schoolId;
    
    private UUID templateId;
    
    private List<UUID> recipientIds;
    
    private String type;
    
    private String subject;
    
    private String message;
    
    private String status;
    
    private String priority;
    
    private Integer totalRecipients;
    
    private Integer sentCount;
    
    private Integer failedCount;
    
    private Integer pendingCount;
    
    private LocalDateTime startedAt;
    
    private LocalDateTime completedAt;
    
    private List<UUID> notificationIds;
    
    private Integer batchSize;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    private UUID createdBy;
    
    private String correlationId;
    
    /**
     * Progress percentage (calculated)
     */
    private Double progressPercentage;
}
