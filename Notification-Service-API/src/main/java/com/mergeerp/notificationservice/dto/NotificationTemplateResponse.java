package com.mergeerp.notificationservice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for notification template details
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class NotificationTemplateResponse {
    
    private UUID id;
    
    private UUID schoolId;
    
    private String templateCode;
    
    private String title;
    
    private String description;
    
    private String type;
    
    private String subjectTemplate;
    
    private String contentTemplate;
    
    private String variablesSchema;
    
    private String locale;
    
    private Integer version;
    
    private Boolean isActive;
    
    private Boolean isSystem;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    private UUID createdBy;
    
    private UUID updatedBy;
}
